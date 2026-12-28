package com.builderefc.box;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class OverlayService extends Service {
  private static volatile boolean showing;
  private View view;
  private WindowManager wm;
  private WindowManager.LayoutParams lp;

  static boolean isShowing() {
    return showing;
  }

  @Override public int onStartCommand(Intent intent, int flags, int startId) {
    if (intent != null && "HIDE".equals(intent.getAction())) {
      off();
      return START_NOT_STICKY;
    }

    startForeground(1, notification());
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
      off();
      return START_NOT_STICKY;
    }
    on();
    return START_STICKY;
  }

  private void on() {
    if (view != null) return;
    wm = (WindowManager) getSystemService(WINDOW_SERVICE);

    TextView button = new TextView(this);
    button.setText("PZ");
    button.setTextColor(0xFFEAFFF0);
    button.setTextSize(17);
    button.setGravity(Gravity.CENTER);
    button.setTypeface(Typeface.DEFAULT_BOLD);
    GradientDrawable background = new GradientDrawable(
        GradientDrawable.Orientation.TL_BR, new int[] {0xFF2BD46A, 0xFF0D5C2E});
    background.setShape(GradientDrawable.OVAL);
    background.setStroke(2, 0x66FFFFFF);
    button.setBackground(background);
    button.setElevation(8 * getResources().getDisplayMetrics().density);
    button.setContentDescription("Открыть PINZONE");

    int size = (int) (54 * getResources().getDisplayMetrics().density);
    lp = new WindowManager.LayoutParams(
        size, size,
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.START;
    lp.x = 20;
    lp.y = 200;

    button.setOnTouchListener(new View.OnTouchListener() {
      private float downX;
      private float downY;
      private int startX;
      private int startY;
      private boolean moved;

      @Override public boolean onTouch(View v, MotionEvent event) {
        switch (event.getAction()) {
          case MotionEvent.ACTION_DOWN:
            downX = event.getRawX();
            downY = event.getRawY();
            startX = lp.x;
            startY = lp.y;
            moved = false;
            return true;
          case MotionEvent.ACTION_MOVE:
            float dx = event.getRawX() - downX;
            float dy = event.getRawY() - downY;
            if (Math.hypot(dx, dy) > 6) moved = true;
            if (moved) {
              lp.x = startX + (int) dx;
              lp.y = startY + (int) dy;
              wm.updateViewLayout(view, lp);
            }
            return true;
          case MotionEvent.ACTION_UP:
            if (!moved) {
              Intent launch = new Intent(OverlayService.this, MainActivity.class)
                  .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
              startActivity(launch);
            }
            return true;
          default:
            return true;
        }
      }
    });

    view = button;
    wm.addView(view, lp);
    showing = true;
  }

  private Notification notification() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      NotificationManager manager = getSystemService(NotificationManager.class);
      manager.createNotificationChannel(new NotificationChannel(
          "pz", "PINZONE", NotificationManager.IMPORTANCE_LOW));
      Intent launch = new Intent(this, MainActivity.class)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
      PendingIntent pending = PendingIntent.getActivity(this, 0, launch,
          PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      return new Notification.Builder(this, "pz")
          .setContentTitle("PINZONE")
          .setContentText("Плавающая кнопка включена")
          .setSmallIcon(android.R.drawable.ic_menu_view)
          .setContentIntent(pending)
          .build();
    }
    return new Notification.Builder(this)
        .setContentTitle("PINZONE")
        .setSmallIcon(android.R.drawable.ic_menu_view)
        .build();
  }

  private void off() {
    if (view != null) {
      wm.removeView(view);
      view = null;
    }
    showing = false;
    stopForeground(true);
    stopSelf();
  }

  @Override public void onDestroy() {
    if (view != null) {
      wm.removeView(view);
      view = null;
    }
    showing = false;
    super.onDestroy();
  }

  @Override public IBinder onBind(Intent intent) {
    return null;
  }
}
