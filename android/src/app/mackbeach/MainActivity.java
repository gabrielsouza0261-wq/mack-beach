package app.mackbeach;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
  static final String HOME = "https://gabrielsouza0261-wq.github.io/mack-beach/";
  WebView web;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    setContentView(web);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setCacheMode(WebSettings.LOAD_DEFAULT);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setUserAgentString(s.getUserAgentString() + " MackBeachApp/1");
    web.setWebChromeClient(new WebChromeClient());
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        String url = u.toString();
        if (url.startsWith(HOME) || "gabrielsouza0261-wq.github.io".equals(u.getHost())) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
        return true;
      }
    });
    web.addJavascriptInterface(new Bridge(), "MackApp");
    if (b != null) web.restoreState(b); else web.loadUrl(HOME);
    Reminders.reschedule(this);
  }

  @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }

  @Override public void onBackPressed() {
    if (web.canGoBack()) web.goBack(); else super.onBackPressed();
  }

  void askNotif() {
    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
      requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
  }

  class Bridge {
    @JavascriptInterface public void setReminders(String json) {
      Reminders.save(MainActivity.this, json);
      if (json != null && json.length() > 2) runOnUiThread(new Runnable() { public void run() { askNotif(); } });
    }
    @JavascriptInterface public void requestNotifications() { runOnUiThread(new Runnable() { public void run() { askNotif(); } }); }
    @JavascriptInterface public void shareFile(String name, String text) {
      Intent i = new Intent(Intent.ACTION_SEND);
      i.setType("text/plain");
      i.putExtra(Intent.EXTRA_SUBJECT, name);
      i.putExtra(Intent.EXTRA_TEXT, text);
      startActivity(Intent.createChooser(i, name));
    }
  }
}
