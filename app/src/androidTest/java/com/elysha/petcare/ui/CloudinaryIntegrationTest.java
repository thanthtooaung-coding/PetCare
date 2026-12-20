package com.elysha.petcare.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import android.graphics.Bitmap;
import android.graphics.Color;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.AppContainer;
import com.elysha.petcare.data.cloud.CloudinaryClient;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.viewmodel.SettingsViewModel;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Talks to the REAL Cloudinary account configured in cloudinary.properties (Firestore/Auth stay on the emulators).
 * Everything it uploads lives under petcare/_selftest-... or under the throw-away test user's own prefix, and is
 * deleted again by the test itself.
 */
@RunWith(AndroidJUnit4.class)
public class CloudinaryIntegrationTest {
    private CloudinaryClient cloud;
    private AppContainer container;
    private ActivityScenario<LoginActivity> scenario;

    @Before public void setUp() {
        cloud = CloudinaryClient.fromBuildConfig();
        assumeTrue("cloudinary.properties is not configured", cloud.isConfigured());
        container = PetCareApp.container(InstrumentationRegistry.getInstrumentation().getTargetContext());
    }

    @After public void tearDown() {
        if (scenario != null) TestSupport.closeQuietly(scenario);
        TestSupport.signOut();
    }

    private static byte[] tinyJpeg() {
        Bitmap b = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        b.eraseColor(Color.rgb(200, 120, 40));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.JPEG, 80, out);
        return out.toByteArray();
    }

    private static int httpStatus(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setUseCaches(false);
        try {
            return c.getResponseCode();
        } finally {
            c.disconnect();
        }
    }

    @Test public void uploadedImageIsReachableAndDeleteByPrefixRemovesIt() throws Exception {
        String prefix = CloudinaryClient.ROOT + "/_selftest-" + System.currentTimeMillis() + "/";
        String url = cloud.upload(tinyJpeg(), prefix + "one");
        cloud.upload(tinyJpeg(), prefix + "two");
        try {
            assertTrue(url, url.startsWith("https://res.cloudinary.com/"));
            assertEquals(200, httpStatus(CloudinaryClient.thumbUrl(url, 32)));
        } finally {
            assertEquals("both images deleted", 2, cloud.deleteByPrefix(prefix));
        }
        assertEquals("nothing left to delete", 0, cloud.deleteByPrefix(prefix));
    }

    @Test public void aLargePickedImageIsScaledDownBeforeItIsUploaded() throws Exception {
        android.content.Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File src = new java.io.File(ctx.getCacheDir(), "big.jpg");
        Bitmap big = Bitmap.createBitmap(3000, 2000, Bitmap.Config.ARGB_8888);
        big.eraseColor(Color.rgb(30, 90, 200));
        try (java.io.FileOutputStream f = new java.io.FileOutputStream(src)) {
            big.compress(Bitmap.CompressFormat.JPEG, 80, f);
        }
        byte[] jpeg = com.elysha.petcare.data.cloud.PhotoCodec.toUploadJpeg(ctx, android.net.Uri.fromFile(src));
        android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        android.graphics.BitmapFactory.decodeByteArray(jpeg, 0, jpeg.length, o);
        assertTrue("sampled down, was 3000 wide: " + o.outWidth, o.outWidth > 0 && o.outWidth < 2000);
        String id = CloudinaryClient.ROOT + "/_selftest-" + System.currentTimeMillis() + "/big";
        cloud.upload(jpeg, id);
        cloud.deleteImage(id);
        //noinspection ResultOfMethodCallIgnored
        src.delete();
    }

    @Test public void singleImageCanBeReplacedAndDeleted() throws Exception {
        String id = CloudinaryClient.ROOT + "/_selftest-" + System.currentTimeMillis() + "/pet";
        String first = cloud.upload(tinyJpeg(), id);
        String second = cloud.upload(tinyJpeg(), id); // same id: replaced, not duplicated
        try {
            assertTrue(first.contains("/petcare/_selftest-") && second.contains("/petcare/_selftest-"));
        } finally {
            cloud.deleteImage(id);
        }
        assertEquals(0, cloud.deleteByPrefix(id.substring(0, id.lastIndexOf('/') + 1)));
    }

    @Test public void deleteAllPhotosRemovesTheUsersImagesAndClearsTheirPetLinks() throws Exception {
        TestSupport.signOut();
        scenario = ActivityScenario.launch(LoginActivity.class);
        TestSupport.registerThroughUi("Photo Tester", TestSupport.uniqueEmail(), "Password123");
        String uid = container.authRepository.uid();
        assertTrue("signed in", uid != null);

        Pet pet = new Pet();
        pet.setName("Milo");
        pet.setSpecies("Cat");
        pet.setId(container.petRepository.newId());
        pet.setPhotoUrl(cloud.upload(tinyJpeg(), CloudinaryClient.publicId(uid, pet.getId())));
        Tasks.await(container.petRepository.savePet(pet), 30, TimeUnit.SECONDS);
        cloud.upload(tinyJpeg(), CloudinaryClient.publicId(uid, "orphan")); // a second image under the same user

        SettingsViewModel vm = new SettingsViewModel(container);
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        vm.deleteAllPhotos(e -> {
            error.set(e);
            done.countDown();
        });
        assertTrue("finished in time", done.await(60, TimeUnit.SECONDS));
        assertNull("no error", error.get());

        assertEquals("every image of this user is gone", 0, cloud.deleteByPrefix(CloudinaryClient.userPrefix(uid)));
        DocumentSnapshot d = Tasks.await(container.firestore.collection("users").document(uid)
                .collection("pets").document(pet.getId()).get(), 30, TimeUnit.SECONDS);
        assertTrue("pet is kept", d.exists());
        assertNull("photo link cleared", d.getString("photoUrl"));
    }
}
