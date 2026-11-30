package io.github.abuelgasimmohamedsaeed.himma;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.net.Uri;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** What the page can ask the phone to do (window.HimmaAndroid in the page). */
final class Bridge {
    private final MainActivity a;

    Bridge(MainActivity a) {
        this.a = a;
    }

    @JavascriptInterface
    public void vibrate(int ms) {
        try {
            Vibrator v = a.getSystemService(Vibrator.class);
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createOneShot(Math.max(1, Math.min(ms, 1000)), VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception ignored) {
        }
    }

    @JavascriptInterface
    public void keepScreenOn(boolean on) {
        a.runOnUiThread(() -> a.keepScreenOn(on));
    }

    @JavascriptInterface
    public void copy(String text) {
        a.runOnUiThread(() -> {
            ClipboardManager cm = a.getSystemService(ClipboardManager.class);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Himma", text));
        });
    }

    /** Saves a file (the CSV export) into the phone's Download folder. */
    @JavascriptInterface
    public boolean saveFile(String name, String text) {
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Downloads.DISPLAY_NAME, name);
            v.put(MediaStore.Downloads.MIME_TYPE, name.endsWith(".csv") ? "text/csv" : "text/plain");
            Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (uri == null) return false;
            try (OutputStream out = a.getContentResolver().openOutputStream(uri)) {
                if (out == null) return false;
                out.write(text.getBytes(StandardCharsets.UTF_8));
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @JavascriptInterface
    public long version() {
        return a.versionCode();
    }
}
