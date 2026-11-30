package io.github.abuelgasimmohamedsaeed.himma;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/** Himma for Android: the online Himma app in a full-screen window, plus vibration, screen-on, files and self-updates. */
public class MainActivity extends Activity {
    static final String URL = "https://abuelgasimmohamedsaeed.github.io/Himma/";
    private static final String HOST = "abuelgasimmohamedsaeed.github.io";
    private static final int BG = 0xFF0A0A0B;

    static volatile boolean visible;
    static MainActivity current;

    private WebView web;
    private long loadedAt;
    private String pendingUpdate;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setNavigationBarContrastEnforced(false);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        web = new WebView(this);
        web.setBackgroundColor(BG);
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsets.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return WindowInsets.CONSUMED;
        });
        setContentView(root);
        WindowInsetsController c = getWindow().getInsetsController();
        if (c != null) {
            c.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS); // light icons on the dark app
        }

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        s.setSupportZoom(false);
        s.setAllowFileAccess(false);
        web.addJavascriptInterface(new Bridge(this), "HimmaAndroid");
        web.setWebViewClient(new Client());
        web.loadUrl(URL);
        loadedAt = System.currentTimeMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        visible = true;
        current = this;
        web.onResume();
        web.resumeTimers();
        long now = System.currentTimeMillis();
        if (now - loadedAt > 6 * 3600_000L) { // open a long time: pick up any new version of the app
            web.reload();
            loadedAt = now;
        }
        if (pendingUpdate != null && getPackageManager().canRequestPackageInstalls()) {
            String url = pendingUpdate;
            pendingUpdate = null;
            Updater.install(this, url);
        } else {
            Updater.check(this);
        }
    }

    @Override
    protected void onPause() {
        visible = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (current == this) current = null;
        web.destroy();
        super.onDestroy();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        // the page closes its own sheets and screens first
        web.evaluateJavascript("window.himmaBack ? himmaBack() : false", r -> {
            if (!"true".equals(r)) moveTaskToBack(true);
        });
    }

    void keepScreenOn(boolean on) {
        if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    long versionCode() {
        try {
            PackageInfo p = getPackageManager().getPackageInfo(getPackageName(), 0);
            return p.getLongVersionCode();
        } catch (Exception e) {
            return 0;
        }
    }

    void offerUpdate(String title, String notes, String apk) {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
                .setTitle("Update Himma")
                .setMessage(title + (notes.isEmpty() ? "" : "\n\n" + notes))
                .setPositiveButton("Update", (d, w) -> {
                    if (getPackageManager().canRequestPackageInstalls()) {
                        Updater.install(this, apk);
                    } else { // Android asks once to let Himma install its own updates
                        pendingUpdate = apk;
                        startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + getPackageName())));
                    }
                })
                .setNegativeButton("Later", null)
                .show();
    }

    private final class Client extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri u = request.getUrl();
            if (HOST.equals(u.getHost()) && u.getPath() != null && u.getPath().startsWith("/Himma")) return false;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, u));
            } catch (Exception ignored) {
            }
            return true;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (!request.isForMainFrame()) return;
            view.loadDataWithBaseURL(null, OFFLINE, "text/html", "utf-8", null);
        }
    }

    private static final String OFFLINE = "<!doctype html><meta name=viewport content='width=device-width,initial-scale=1'>"
            + "<body style='margin:0;min-height:100vh;display:grid;place-items:center;background:#0a0a0b;color:#eceae4;"
            + "font:16px system-ui,sans-serif;text-align:center'><div style='padding:24px'>"
            + "<p style='font-size:22px;margin:0 0 10px'>Himma needs the internet once</p>"
            + "<p style='color:#8b8a90;margin:0 0 24px'>After the first time it works offline.</p>"
            + "<button onclick=\"location.href='" + URL + "'\" style='height:48px;padding:0 28px;border:0;border-radius:999px;"
            + "background:#d6b46a;color:#16130b;font:600 15px system-ui'>Try again</button></div>";
}
