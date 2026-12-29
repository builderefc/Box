package com.builderefc.box;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
  private volatile boolean overlayPermissionRequestPending;

  @Override public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getBridge().getWebView().addJavascriptInterface(new Bridge(), "PinzoneBridge");
  }

  @Override public void onResume() {
    super.onResume();
    if (!overlayPermissionRequestPending) return;

    overlayPermissionRequestPending = false;
    boolean granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.M
        || Settings.canDrawOverlays(this);
    if (granted) startOverlayService();
    getBridge().getWebView().evaluateJavascript(
        "window.overlayPermissionReturned && window.overlayPermissionReturned(" + granted + ")",
        null);
  }

  private void startOverlayService() {
    Intent intent = new Intent(this, OverlayService.class).setAction("SHOW");
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      startForegroundService(intent);
    } else {
      startService(intent);
    }
  }

  class Bridge {
    @JavascriptInterface public boolean hasOverlayPermission() {
      return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
          || Settings.canDrawOverlays(MainActivity.this);
    }

    @JavascriptInterface public void requestOverlayPermission() {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
          && !Settings.canDrawOverlays(MainActivity.this)) {
        runOnUiThread(() -> {
          overlayPermissionRequestPending = true;
          startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
              Uri.parse("package:" + getPackageName())));
        });
      }
    }

    @JavascriptInterface public boolean isOverlayShowing() {
      return OverlayService.isShowing();
    }

    @JavascriptInterface public void showLogo() {
      if (!hasOverlayPermission()) {
        requestOverlayPermission();
        return;
      }
      startOverlayService();
    }

    @JavascriptInterface public void hideLogo() {
      startService(new Intent(MainActivity.this, OverlayService.class).setAction("HIDE"));
    }
  }
}
