public class OverlayService extends Service {
  View view; WindowManager wm; WindowManager.LayoutParams lp;

  @Override public int onStartCommand(Intent in, int f, int s) {
    if ("HIDE".equals(in.getAction())) { off(); return START_NOT_STICKY; }
    on(); return START_STICKY;
  }

  void on() {
    if (view != null || !Settings.canDrawOverlays(this)) return;
    wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    TextView tv = new TextView(this);
    tv.setText("PZ"); tv.setTextColor(0xFFFFFFFF); tv.setTextSize(18);
    tv.setGravity(Gravity.CENTER); tv.setTypeface(Typeface.DEFAULT_BOLD);
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(0xEE0B0B0F); bg.setCornerRadius(24); bg.setStroke(4, 0xFF00E5FF);
    tv.setBackground(bg);
    int sz = (int)(56 * getResources().getDisplayMetrics().density);
    view = tv;
    lp = new WindowManager.LayoutParams(sz, sz,
        Build.VERSION.SDK_INT >= 26
          ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
          : WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
          | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.START; lp.x = 20; lp.y = 200;
    tv.setOnTouchListener(new View.OnTouchListener() {
      float dx, dy; int x0, y0;
      public boolean onTouch(View v, MotionEvent e) {
        switch (e.getAction()) {
          case MotionEvent.ACTION_DOWN:
            dx = e.getRawX(); dy = e.getRawY(); x0 = lp.x; y0 = lp.y; return true;
          case MotionEvent.ACTION_MOVE:
            lp.x = x0 + (int)(e.getRawX() - dx);
            lp.y = y0 + (int)(e.getRawY() - dy);
            wm.updateViewLayout(view, lp); return true;
        }
        return true;
      }
    });
    wm.addView(view, lp);
    startForeground(1, note());
  }

  Notification note() {
    if (Build.VERSION.SDK_INT >= 26) {
      NotificationManager nm = getSystemService(NotificationManager.class);
      nm.createNotificationChannel(new NotificationChannel("pz", "PINZONE",
          NotificationManager.IMPORTANCE_LOW));
      return new Notification.Builder(this, "pz")
          .setContentTitle("PINZONE").setSmallIcon(android.R.drawable.ic_menu_view).build();
    }
    return new Notification.Builder(this).setContentTitle("PINZONE").build();
  }

  void off() {
    if (view != null) { wm.removeView(view); view = null; }
    stopForeground(true); stopSelf();
  }
  @Override public IBinder onBind(Intent i) { return null; }
}
