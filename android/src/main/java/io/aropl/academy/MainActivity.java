package io.aropl.academy;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final String GUIDE_SLOT = "<script type=\"text/plain\" id=\"guide\"></script>";
    private WebView web;

    @SuppressLint("SetJavaScriptEnabled")
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(0x21, 0x06, 0x08));
        getWindow().setNavigationBarColor(Color.rgb(0x21, 0x06, 0x08));
        String page;
        String guide;
        try {
            page = read("academy.html");
            guide = read("CHAT.md").trim();
        } catch (IOException error) {
            Toast.makeText(this, R.string.unavailable, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // CHAT.md stays the one source of the tutor guide; the page only holds its slot.
        // Script text is raw, so the guide goes in as is; it must never close the script itself.
        if (guide.toLowerCase(java.util.Locale.ROOT).contains("</script") || !page.contains(GUIDE_SLOT)) {
            Toast.makeText(this, R.string.unavailable, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        page = page.replace(GUIDE_SLOT,
                "<script type=\"text/plain\" id=\"guide\">" + guide + "</script>");

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(0x21, 0x06, 0x08));
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setDomStorageEnabled(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true; // the page is self-contained; never navigate away
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");
        web.loadDataWithBaseURL("https://aropl.academy.local/", page, "text/html", "utf-8", null);
        setContentView(web);
    }

    @Override protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }

    private String read(String asset) throws IOException {
        try (InputStream in = getAssets().open(asset)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private final class Bridge {
        @JavascriptInterface public void copy(String text) {
            if (!Lesson.fits(text)) return;
            runOnUiThread(() -> {
                ClipData clip = ClipData.newPlainText(getString(R.string.app_name), text);
                if (Build.VERSION.SDK_INT >= 24) {
                    PersistableBundle flags = new PersistableBundle();
                    flags.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                    clip.getDescription().setExtras(flags);
                }
                getSystemService(ClipboardManager.class).setPrimaryClip(clip);
            });
        }

        @JavascriptInterface public void share(String text) {
            if (!Lesson.fits(text)) return;
            runOnUiThread(() -> {
                Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, text);
                try {
                    startActivity(Intent.createChooser(send, getString(R.string.share)));
                } catch (ActivityNotFoundException error) {
                    Toast.makeText(MainActivity.this, R.string.no_target, Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}
