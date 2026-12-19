package com.elysha.petcare.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.data.local.PhotoStorage;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;

/** Pet photos live in the app's private storage; only a relative path is kept elsewhere. */
@RunWith(AndroidJUnit4.class)
public class PhotoPersistenceTest {
    private Context context;
    private File source;
    private String stored;

    @Before public void setUp() throws Exception {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Bitmap bmp = Bitmap.createBitmap(3000, 2000, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(Color.rgb(200, 100, 50));
        source = new File(context.getCacheDir(), "picked-" + System.nanoTime() + ".png");
        try (FileOutputStream out = new FileOutputStream(source)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        bmp.recycle();
    }

    @After public void tearDown() {
        if (stored != null) new PhotoStorage(context).delete(stored);
        //noinspection ResultOfMethodCallIgnored
        source.delete();
    }

    @Test public void importedPhotoIsRelativeScaledAndInsideTheAppFolder() throws Exception {
        stored = new PhotoStorage(context).importPhoto(Uri.fromFile(source));
        assertFalse("must be a relative path", stored.startsWith("/"));
        assertTrue(stored.startsWith(PhotoStorage.DIR + "/"));
        File f = new PhotoStorage(context).resolve(stored);
        assertNotNull(f);
        assertTrue(f.getPath().startsWith(context.getFilesDir().getCanonicalPath()));
        android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        android.graphics.BitmapFactory.decodeFile(f.getPath(), o);
        assertTrue("a 3000 px photo is sampled down on import (was " + Math.max(o.outWidth, o.outHeight) + ")", Math.max(o.outWidth, o.outHeight) < 2000);
    }

    @Test public void photoSurvivesANewStorageInstanceAsAfterARestart() throws Exception {
        stored = new PhotoStorage(context).importPhoto(Uri.fromFile(source));
        PhotoStorage afterRestart = new PhotoStorage(context.getApplicationContext());
        assertTrue(afterRestart.exists(stored));
        Bitmap thumb = afterRestart.loadScaled(stored, 160);
        assertNotNull(thumb);
        assertTrue(thumb.getWidth() <= 640);
    }

    @Test public void deletedOrMissingPhotosAreHandledWithoutAnException() throws Exception {
        PhotoStorage s = new PhotoStorage(context);
        stored = s.importPhoto(Uri.fromFile(source));
        s.delete(stored);
        assertFalse(s.exists(stored));
        assertNull("a missing file yields null so the UI shows the placeholder", s.loadScaled(stored, 160));
        assertNull(s.loadScaled(null, 160));
        assertNull(s.loadScaled("", 160));
        stored = null;
    }

    @Test public void pathsThatEscapeThePhotoFolderAreRefused() {
        PhotoStorage s = new PhotoStorage(context);
        assertNull(s.resolve("../databases/anything"));
        assertNull(s.resolve(PhotoStorage.DIR + "/../../x"));
        assertFalse(s.exists("../shared_prefs"));
        assertEquals(null, s.loadScaled("../shared_prefs", 100));
    }

    @Test public void corruptedPhotoFileGivesNullNotACrash() throws Exception {
        PhotoStorage s = new PhotoStorage(context);
        stored = s.importPhoto(Uri.fromFile(source));
        try (FileOutputStream out = new FileOutputStream(s.resolve(stored))) {
            out.write(new byte[]{1, 2, 3, 4});
        }
        assertNull(s.loadScaled(stored, 160));
    }
}
