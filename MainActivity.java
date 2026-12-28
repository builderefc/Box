package com.builderefc.box;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
  @Override public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getBridge().getWebView().addJavascriptInterface(new Bridge(), "PinzoneBridge");
  }

  class Bridge {
    @JavascriptInterface public boolean hasOverlayPermission() {
      return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
          || Settings.canDrawOverlays(MainActivity.this);
    }

    @JavascriptInterface public void requestOverlayPermission() {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
          && !Settings.canDrawOverlays(MainActivity.this)) {
        runOnUiThread(() -> startActivity(new Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:" + getPackageName()))));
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
      Intent intent = new Intent(MainActivity.this, OverlayService.class).setAction("SHOW");
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        startForegroundService(intent);
      } else {
        startService(intent);
      }
    }

    @JavascriptInterface public void hideLogo() {
      startService(new Intent(MainActivity.this, OverlayService.class).setAction("HIDE"));
    }
  }
}
