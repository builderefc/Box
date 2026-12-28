public class MainActivity extends AppCompatActivity {
  WebView web;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    setContentView(web);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.addJavascriptInterface(new Bridge(), "PinzoneBridge");
    web.loadUrl("file:///android_asset/www/index.html");
  }
  class Bridge {
    @JavascriptInterface public boolean hasOverlayPermission() {
      return Settings.canDrawOverlays(MainActivity.this);
    }
    @JavascriptInterface public void requestOverlayPermission() {
      startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
          Uri.parse("package:" + getPackageName())));
    }
    @JavascriptInterface public void showLogo() {
      Intent i = new Intent(MainActivity.this, OverlayService.class).setAction("SHOW");
      if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
    }
    @JavascriptInterface public void hideLogo() {
      startService(new Intent(MainActivity.this, OverlayService.class).setAction("HIDE"));
    }
  }
}
