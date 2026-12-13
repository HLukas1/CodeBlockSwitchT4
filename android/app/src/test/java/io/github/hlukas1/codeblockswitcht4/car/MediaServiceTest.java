package io.github.hlukas1.codeblockswitcht4.car;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.os.Looper;
import android.os.Process;
import android.support.v4.media.MediaBrowserCompat.MediaItem;
import android.support.v4.media.MediaMetadataCompat;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.hlukas1.codeblockswitcht4.DemoLink;
import io.github.hlukas1.codeblockswitcht4.Link;

/** Bedient die Medien-Ansicht mit dem simulierten Gerät. Die Bilder landen in build/media-art. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MediaServiceTest {

    private final List<String> posts = new ArrayList<>();
    private ServiceController<T4MediaService> controller;
    private T4MediaService service;

    @Before
    public void start() {
        Link demo = new DemoLink();
        Link.replace(new Link() {
            {
                setState(State.READY);
            }

            @Override public boolean hasDevice() { return true; }
            @Override public void acquire(Object holder, boolean canPair) { assertFalse(canPair); }
            @Override public void release(Object holder) { }
            @Override public void retry() { }
            @Override public void request(String method, String url, Reply reply) {
                if (method.equals("POST")) posts.add(url);
                demo.request(method, url, reply);
            }
        });
        controller = Robolectric.buildService(T4MediaService.class).create();
        service = controller.get();
        assertNotNull(service.onGetRoot(service.getPackageName(), Process.myUid(), null));
        idle(300);
    }

    @After
    public void stop() {
        controller.destroy();
    }

    private static void idle(long ms) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }

    private String title() {
        return service.shown.getString(MediaMetadataCompat.METADATA_KEY_TITLE);
    }

    private String text() {
        return service.shown.getString(MediaMetadataCompat.METADATA_KEY_ARTIST);
    }

    private void art(String name) throws Exception {
        Bitmap b = service.shown.getBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART);
        assertNotNull(b);
        File dir = new File("build/media-art");
        dir.mkdirs();
        try (FileOutputStream out = new FileOutputStream(new File(dir, name + ".png"))) {
            b.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
    }

    private boolean has(String parent, String id) {
        for (MediaItem i : service.children(parent)) if (id.equals(i.getMediaId())) return true;
        return false;
    }

    @Test
    public void strangersGetNothing() {
        assertNull(service.onGetRoot("com.example.fremd", Process.myUid(), null));
        assertNull(service.onGetRoot("com.google.android.projection.gearhead", 12345, null));
    }

    @Test
    public void everyFolderOpensAndBrowsingNeverWrites() {
        Set<String> seen = new HashSet<>();
        crawl("root", 0, seen);
        assertEquals(4, service.children("root").size());
        assertTrue(has("range/241", "mwb/255"));
        assertFalse(has("range/241", "mwb/256"));
        assertEquals(new ArrayList<String>(), posts);
    }

    private void crawl(String parent, int depth, Set<String> seen) {
        assertTrue(parent, depth < 5);
        List<MediaItem> items = service.children(parent);
        assertFalse(parent, items.isEmpty());
        for (MediaItem i : items) {
            assertFalse(parent, String.valueOf(i.getDescription().getTitle()).isEmpty());
            if (i.isBrowsable() && seen.add(i.getMediaId())) crawl(i.getMediaId(), depth + 1, seen);
        }
    }

    @Test
    public void liveValuesAndSkipping() throws Exception {
        service.play("live/o/0");
        idle(300);
        assertEquals("Live", title());
        art("live");
        service.skip(1);
        idle(300);
        service.skip(1);
        idle(300);
        assertEquals("Spannung", text());
        assertTrue(title(), title().endsWith(" V"));
        art("wert");
        service.skip(1);
        idle(300);
        assertEquals("Ladedruck", text());
        String before = title();
        idle(4000);
        assertFalse("Wert aktualisiert sich", before.equals(title()));
        assertTrue(posts.isEmpty());
    }

    @Test
    public void codeblockNeedsConfirmation() throws Exception {
        assertTrue(has("cb", "cb/to/3"));
        for (MediaItem i : service.children("cb")) if (i.getMediaId().startsWith("cb/to")) assertTrue(i.isBrowsable());
        service.play("cb/do/3");
        idle(2500);
        assertEquals("[/api/codeblock?to=3]", posts.toString());
        assertEquals("Aktiv: 138 PS", text());
        art("codeblock");
        assertTrue(has("cb", "cb/ack"));
        service.play("cb/ack");
        idle(2500);
        assertTrue(has("cb", "cb/to/2"));
    }

    @Test
    public void faults() throws Exception {
        service.play("fread/01");
        idle(4000);
        assertEquals("6 Fehler gelesen", text());
        assertTrue(has("fault/01", "fe/01/5"));
        art("fehler");
        service.skip(1);
        idle(300);
        assertTrue(title(), title().startsWith("00550"));
        art("fehler_detail");
        service.play("fread/ALL");
        idle(30000);
        assertEquals("6 Fehler", text());
        assertTrue(has("fault/ALL", "fe/ALL/5"));
        service.play("fclear/01");
        idle(4000);
        assertEquals("Kein Fehler erkannt", text());
        assertFalse(has("fault/01", "fe/01/0"));
    }

    @Test
    public void blocksAndService() throws Exception {
        service.play("mwb/1");
        idle(1500);
        assertEquals("Block 1", title());
        assertEquals("Einspritzmenge", text());
        art("messwerte");
        service.skip(-1);
        idle(1500);
        assertEquals("Block 255", title());

        assertFalse(has("svc", "svc/ask"));
        service.play("svc/read");
        idle(4000);
        assertTrue(has("svc", "svc/ask"));
        art("service");
        service.play("svc/do");
        idle(4000);
        assertEquals("/api/adapt/write?ch=2&v=0", posts.get(posts.size() - 1));
        assertTrue(text(), text().startsWith("Service zurückgesetzt"));
        idle(6000);
        assertEquals("Service", title());
    }

    @Test
    public void pauseStopsPolling() {
        service.play("live/v/2");
        idle(300);
        service.pause();
        idle(300);
        String before = title();
        idle(5000);
        assertEquals(before, title());
    }
}
