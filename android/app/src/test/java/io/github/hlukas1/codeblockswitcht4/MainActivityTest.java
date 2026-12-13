package io.github.hlukas1.codeblockswitcht4;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.net.Uri;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
public class MainActivityTest {

    private static WebResourceRequest request(String url) {
        return new WebResourceRequest() {
            public Uri getUrl() { return Uri.parse(url); }
            public boolean isForMainFrame() { return true; }
            public boolean isRedirect() { return false; }
            public boolean hasGesture() { return false; }
            public String getMethod() { return "GET"; }
            public Map<String, String> getRequestHeaders() { return Collections.emptyMap(); }
        };
    }

    private static void run(Link link) throws Exception {
        Link.replace(link);
        ActivityController<MainActivity> c = Robolectric.buildActivity(MainActivity.class,
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class)).setup();
        ViewGroup root = c.get().findViewById(android.R.id.content);
        WebView web = (WebView) ((ViewGroup) root.getChildAt(0)).getChildAt(0);
        assertEquals("https://t4.invalid/", Shadows.shadowOf(web).getLastLoadedUrl());

        for (String p : new String[]{"", "mwb", "faults", "oled", "settings", "service"}) {
            WebResourceResponse r = Shadows.shadowOf(web).getWebViewClient()
                    .shouldInterceptRequest(web, request("https://t4.invalid/" + p));
            String html = new String(r.getData().readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(p, html.contains("<head>\n<script src=\"/bridge.js\">") && html.contains("</html>"));
            // Brücke genau einmal, sonst zerreißt sie die Berichtsvorlage der Fehler-Seite
            assertEquals(p, html.indexOf("/bridge.js"), html.lastIndexOf("/bridge.js"));
            // Ausgelieferte Seiten ablegen, um ihre Skripte außerhalb zu prüfen
            java.io.File dir = new java.io.File("build/served-pages");
            dir.mkdirs();
            java.nio.file.Files.write(new java.io.File(dir, (p.isEmpty() ? "index" : p) + ".html").toPath(),
                    html.getBytes(StandardCharsets.UTF_8));
        }
        for (String p : new String[]{"bridge.js", "app.css?v=1", "icon.png"}) {
            assertNotNull(p, Shadows.shadowOf(web).getWebViewClient()
                    .shouldInterceptRequest(web, request("https://t4.invalid/" + p)).getData());
        }
        assertEquals(404, Shadows.shadowOf(web).getWebViewClient()
                .shouldInterceptRequest(web, request("https://example.com/")).getStatusCode());
        c.pause().stop().start().resume().pause().stop().destroy();
    }

    @Test
    public void startsWithDemo() throws Exception {
        run(new DemoLink());
    }

    @Test
    public void startsWithBluetoothAndAsksForPermission() throws Exception {
        BleLink link = new BleLink(ApplicationProvider.getApplicationContext());
        run(link);
        link.acquire(this, true);
        assertEquals(Link.State.NO_PERMISSION, link.state());
    }
}
