package com.elysha.petcare.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.elysha.petcare.data.cloud.CloudinaryClient;
import com.elysha.petcare.data.cloud.PhotoCodec;

import org.junit.Test;

import java.util.TreeMap;

public class CloudinaryClientTest {
    @Test public void signatureMatchesCloudinaryDocumentationExample() {
        TreeMap<String, String> p = new TreeMap<>();
        p.put("timestamp", "1315060510");
        p.put("public_id", "sample_image");
        p.put("eager", "w_400,h_300,c_pad|w_260,h_200,c_crop");
        assertEquals("bfd09f95f331f558cbd1320e67aa8d488770583e", CloudinaryClient.sign(p, "abcd"));
    }

    @Test public void publicIdsAndPrefixesAreScopedPerUser() {
        assertEquals("petcare/u1/p9", CloudinaryClient.publicId("u1", "p9"));
        assertEquals("petcare/u1/", CloudinaryClient.userPrefix("u1"));
        // a prefix delete for u1 must not match u10
        assertFalse(CloudinaryClient.publicId("u10", "p").startsWith(CloudinaryClient.userPrefix("u1")));
    }

    @Test public void thumbnailUrlInsertsTheTransformationAfterUpload() {
        String url = "https://res.cloudinary.com/demo/image/upload/v123/petcare/u1/p9.jpg";
        assertEquals("https://res.cloudinary.com/demo/image/upload/w_160,h_160,c_fill,q_auto/v123/petcare/u1/p9.jpg",
                CloudinaryClient.thumbUrl(url, 160));
        assertEquals("https://example.com/x.jpg", CloudinaryClient.thumbUrl("https://example.com/x.jpg", 160));
    }

    @Test public void unconfiguredClientSaysSo() {
        assertFalse(new CloudinaryClient("", "", "").isConfigured());
        assertTrue(new CloudinaryClient("c", "k", "s").isConfigured());
    }

    @Test public void sampleSizeKeepsTheLongestEdgeAtLeastTheTarget() {
        assertEquals(1, PhotoCodec.sampleSize(1000, 800, 1280));
        assertEquals(2, PhotoCodec.sampleSize(3000, 2000, 1280));
        assertEquals(4, PhotoCodec.sampleSize(6000, 4000, 1280));
    }

    @Test public void routineImagesStayInsideTheUsersFolderAndNeverMatchAPetPhoto() {
        String id = CloudinaryClient.routinePublicId("u1", "x");
        assertEquals("petcare/u1/routine_x", id);
        assertTrue(id.startsWith(CloudinaryClient.userPrefix("u1")));
        assertNotEquals(CloudinaryClient.publicId("u1", "x"), id);
    }

    @Test public void toyPhotosBelongToTheUserAndNeverReplaceAPetPhoto() {
        String id = CloudinaryClient.toyPublicId("u1", "x");
        assertEquals("petcare/u1/toy_x", id);
        assertTrue(id.startsWith(CloudinaryClient.userPrefix("u1")));
        assertNotEquals(CloudinaryClient.publicId("u1", "x"), id);
    }
}
