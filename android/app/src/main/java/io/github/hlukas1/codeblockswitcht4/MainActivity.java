package io.github.hlukas1.codeblockswitcht4;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.webkit.JavascriptInterface;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Zeigt die Seiten aus WebPages.h. Statt über WLAN gehen die Anfragen der
 * Seiten (fetch '/api/...') über die Brücke in app.js an die Bluetooth-Verbindung.
 */
public final class MainActivity extends ComponentActivity implements Link.Listener {

    private static final String HOST = "t4.invalid";   // wird nie im Internet aufgelöst
    private static final String HOME = "https://" + HOST + "/";

    private static final Map<String, String> PAGES = new HashMap<>();

    static {
        PAGES.put("/", "web/index.html");
        PAGES.put("/mwb", "web/mwb.html");
        PAGES.put("/faults", "web/faults.html");
        PAGES.put("/oled", "web/oled.html");
        PAGES.put("/settings", "web/settings.html");
        PAGES.put("/service", "web/service.html");
        PAGES.put("/app.css", "web/app.css");
        PAGES.put("/icon.png", "web/icon.png");
        PAGES.put("/bridge.js", "bridge.js");
    }

    private WebView web;
    private Link link;
    private boolean asked;
    private String reportHtml;

    private ActivityResultLauncher<String[]> askPermission;
    private ActivityResultLauncher<Intent> enableBluetooth;
    private ActivityResultLauncher<String> saveReport;

    @Override
    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT));

        if (BuildConfig.DEBUG && getIntent().getBooleanExtra("demo", false) && !(Link.get(this) instanceof DemoLink)) {
            Link.replace(new DemoLink());
        }
        link = Link.get(this);

        askPermission = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(), r -> link.retry());
        enableBluetooth = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), r -> link.retry());
        saveReport = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/html"), this::writeReport);

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);   // merkt sich Block und Steuergerät
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.addJavascriptInterface(new Bridge(), "T4Native");
        web.setWebViewClient(new Pages());
        web.setWebChromeClient(new Dialogs());

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        root.addView(web);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets i = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        setContentView(root);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (HOME.equals(web.getUrl())) finish();
                else web.loadUrl(HOME);
            }
        });

        web.loadUrl(HOME);
    }

    @Override
    protected void onStart() {
        super.onStart();
        link.addListener(this);
        link.acquire(this, true);
        web.onResume();
        web.resumeTimers();
        onLinkState(link.state());
        if (link.state() == Link.State.NO_PERMISSION && !asked) {
            asked = true;
            askPermission.launch(BleLink.permissions());
        }
    }

    @Override
    protected void onStop() {
        // Seiten anhalten, sonst würde z. B. die Fehler-Seite im Hintergrund
        // weiter abfragen und die Live-Werte in Android Auto blockieren
        web.onPause();
        web.pauseTimers();
        link.removeListener(this);
        link.release(this);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        web.resumeTimers();
        web.destroy();
        super.onDestroy();
    }

    @Override
    public void onLinkState(Link.State state) {
        web.evaluateJavascript("window.t4State&&t4State('" + state + "'," + link.hasDevice() + ")", null);
    }

    private void act() {
        switch (link.state()) {
            case NO_PERMISSION:
                boolean explain = false;
                for (String p : BleLink.permissions()) explain |= shouldShowRequestPermissionRationale(p);
                if (asked && !explain) {
                    // Zweimal abgelehnt: Android fragt nicht mehr, nur noch über die App-Infos
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", getPackageName(), null)));
                } else {
                    asked = true;
                    askPermission.launch(BleLink.permissions());
                }
                break;
            case BLUETOOTH_OFF:
                enableBluetooth.launch(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
                break;
            case BOND_LOST:
                startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                break;
            default:
                link.retry();
        }
    }

    private void writeReport(Uri uri) {
        String html = reportHtml;
        reportHtml = null;
        if (uri == null || html == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IOException("kein Zugriff");
            out.write(html.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Bericht gespeichert", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Speichern fehlgeschlagen", Toast.LENGTH_LONG).show();
        }
    }

    /** Von den Seiten aus aufrufbar, läuft in einem eigenen Thread. */
    private final class Bridge {

        @JavascriptInterface
        public void request(int id, String method, String url) {
            if (!url.startsWith("/api/")) return;
            runOnUiThread(() -> link.request(method, url, (status, body) ->
                    web.evaluateJavascript("window.t4Reply&&t4Reply(" + id + "," + status + ","
                            + JSONObject.quote(body) + ")", null)));
        }

        @JavascriptInterface
        public void ready() {
            runOnUiThread(() -> onLinkState(link.state()));
        }

        @JavascriptInterface
        public void act() {
            runOnUiThread(MainActivity.this::act);
        }

        @JavascriptInterface
        public void save(String name, String html) {
            runOnUiThread(() -> {
                reportHtml = html;
                try {
                    saveReport.launch(name);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this, "Keine Dateien-App gefunden", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    /** Liefert alle Seiten aus der App, es wird nie etwas aus dem Netz geladen. */
    private final class Pages extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return !HOST.equals(request.getUrl().getHost());
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if ("blob".equals(url.getScheme()) || "data".equals(url.getScheme())) return null;

            String asset = HOST.equals(url.getHost()) ? PAGES.get(url.getPath()) : null;
            if (asset == null) return notFound();
            try (InputStream in = getAssets().open(asset)) {
                byte[] data = readAll(in);
                if (asset.endsWith(".html")) {
                    // Nur das erste <head>: die Fehler-Seite enthält im Skript noch
                    // eines für den Bericht, dort würde </script> das Skript beenden
                    String html = new String(data, StandardCharsets.UTF_8)
                            .replaceFirst("<head>", "<head>\n<script src=\"/bridge.js\"></script>");
                    data = html.getBytes(StandardCharsets.UTF_8);
                }
                String type = asset.endsWith(".html") ? "text/html"
                        : asset.endsWith(".css") ? "text/css"
                        : asset.endsWith(".js") ? "text/javascript" : "image/png";
                return new WebResourceResponse(type, "utf-8", new ByteArrayInputStream(data));
            } catch (IOException e) {
                return notFound();
            }
        }

        private WebResourceResponse notFound() {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found",
                    new HashMap<>(), new ByteArrayInputStream(new byte[0]));
        }

        private byte[] readAll(InputStream in) throws IOException {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    /** confirm() und prompt() der Seiten als Android-Dialoge. */
    private final class Dialogs extends WebChromeClient {

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
            new AlertDialog.Builder(MainActivity.this)
                    .setMessage(message)
                    .setPositiveButton("Ja", (d, w) -> result.confirm())
                    .setNegativeButton("Abbrechen", (d, w) -> result.cancel())
                    .setOnCancelListener(d -> result.cancel())
                    .show();
            return true;
        }

        @Override
        public boolean onJsPrompt(WebView view, String url, String message, String value, JsPromptResult result) {
            EditText input = new EditText(MainActivity.this);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input.setText(value);
            input.selectAll();
            int pad = Math.round(20 * getResources().getDisplayMetrics().density);
            FrameLayout box = new FrameLayout(MainActivity.this);
            box.setPadding(pad, 0, pad, 0);
            box.addView(input);
            new AlertDialog.Builder(MainActivity.this)
                    .setMessage(message)
                    .setView(box)
                    .setPositiveButton("Speichern", (d, w) -> result.confirm(input.getText().toString()))
                    .setNegativeButton("Abbrechen", (d, w) -> result.cancel())
                    .setOnCancelListener(d -> result.cancel())
                    .show();
            return true;
        }
    }
}
