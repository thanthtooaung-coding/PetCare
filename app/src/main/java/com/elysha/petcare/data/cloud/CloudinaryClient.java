package com.elysha.petcare.data.cloud;

import android.util.Base64;

import com.elysha.petcare.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Minimal Cloudinary client over HttpURLConnection (no SDK). Pet photos live at
 * {@code petcare/<uid>/<petId>} and routine images at {@code petcare/<uid>/routine_<routineId>}, so one prefix delete removes everything a user uploaded.
 *
 * <p>Uploads use the signed Upload API; deletes use the Admin API with Basic auth. Both need the API secret,
 * which is compiled into the app from the git-ignored {@code cloudinary.properties}. All methods block:
 * call them from a background thread.
 */
public class CloudinaryClient {
    public static final String ROOT = "petcare";
    private static final String API = "https://api.cloudinary.com/v1_1/";
    private static final int CONNECT_MS = 15000;
    private static final int READ_MS = 60000;

    private final String cloud;
    private final String key;
    private final String secret;

    public CloudinaryClient(String cloud, String key, String secret) {
        this.cloud = cloud == null ? "" : cloud;
        this.key = key == null ? "" : key;
        this.secret = secret == null ? "" : secret;
    }

    public static CloudinaryClient fromBuildConfig() {
        return new CloudinaryClient(BuildConfig.CLOUDINARY_CLOUD_NAME, BuildConfig.CLOUDINARY_API_KEY,
                BuildConfig.CLOUDINARY_API_SECRET);
    }

    public boolean isConfigured() {
        return !cloud.isEmpty() && !key.isEmpty() && !secret.isEmpty();
    }

    // ---------------------------------------------------------------- pure helpers (unit tested)

    public static String publicId(String uid, String petId) {
        return ROOT + "/" + uid + "/" + petId;
    }

    /** Routine images share the user's folder, so "delete all my photos" and account deletion remove them too. */
    public static String routinePublicId(String uid, String routineId) {
        return userPrefix(uid) + "routine_" + routineId;
    }

    /** {@code photoId} is made once per photo and kept in the toy's own data, because toys have no id. */
    public static String toyPublicId(String uid, String photoId) {
        return userPrefix(uid) + "toy_" + photoId;
    }

    public static String userPrefix(String uid) {
        return ROOT + "/" + uid + "/";
    }

    /** Asks the CDN for a cropped, compressed rendition so lists never download the full image. */
    public static String thumbUrl(String url, int px) {
        if (url == null) return null;
        String marker = "/image/upload/";
        int i = url.indexOf(marker);
        if (i < 0) return url;
        int at = i + marker.length();
        return url.substring(0, at) + "w_" + px + ",h_" + px + ",c_fill,q_auto/" + url.substring(at);
    }

    /** SHA-1 hex of "k1=v1&k2=v2" (keys sorted) followed directly by the secret. */
    public static String sign(SortedMap<String, String> params, String secret) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (sb.length() > 0) sb.append('&');
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        sb.append(secret);
        try {
            byte[] d = MessageDigest.getInstance("SHA-1").digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : d) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------------------------------------------------------------- network

    /** Uploads (or replaces) the image at {@code publicId} and returns its https URL. */
    public String upload(byte[] jpeg, String publicId) throws IOException {
        requireConfigured();
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        TreeMap<String, String> signed = new TreeMap<>();
        signed.put("invalidate", "true");
        signed.put("overwrite", "true");
        signed.put("public_id", publicId);
        signed.put("timestamp", timestamp);
        String signature = sign(signed, secret);

        String boundary = "petcare" + UUID.randomUUID().toString().replace("-", "");
        HttpURLConnection c = open(API + cloud + "/image/upload", "POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        try (OutputStream out = c.getOutputStream()) {
            for (Map.Entry<String, String> e : signed.entrySet()) writeField(out, boundary, e.getKey(), e.getValue());
            writeField(out, boundary, "api_key", key);
            writeField(out, boundary, "signature", signature);
            out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"photo.jpg\"\r\n"
                    + "Content-Type: image/jpeg\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(jpeg);
            out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        }
        JSONObject json = readJson(c);
        String url = json.optString("secure_url", "");
        if (url.isEmpty()) throw new CloudinaryException("Upload response had no URL", c.getResponseCode());
        return url;
    }

    /** Deletes one image. A missing image is not an error. */
    public void deleteImage(String publicId) throws IOException {
        requireConfigured();
        HttpURLConnection c = open(API + cloud + "/resources/image/upload?invalidate=true&public_ids[]=" + enc(publicId), "DELETE");
        c.setRequestProperty("Authorization", basicAuth());
        readJson(c);
    }

    /** Deletes every image whose public id starts with {@code prefix}; returns how many were removed. */
    public int deleteByPrefix(String prefix) throws IOException {
        requireConfigured();
        int removed = 0;
        for (int round = 0; round < 50; round++) { // each call removes up to 1000 images and says if more remain
            HttpURLConnection c = open(API + cloud + "/resources/image/upload?invalidate=true&prefix=" + enc(prefix), "DELETE");
            c.setRequestProperty("Authorization", basicAuth());
            JSONObject json = readJson(c);
            JSONObject deleted = json.optJSONObject("deleted");
            if (deleted != null) {
                java.util.Iterator<String> it = deleted.keys();
                while (it.hasNext()) if ("deleted".equals(deleted.optString(it.next()))) removed++;
            }
            if (!json.optBoolean("partial", false)) break;
        }
        return removed;
    }

    // ---------------------------------------------------------------- plumbing

    private void requireConfigured() throws CloudinaryException {
        if (!isConfigured()) throw new CloudinaryException("Photo service is not configured", 0);
    }

    private String basicAuth() {
        return "Basic " + Base64.encodeToString((key + ":" + secret).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
    }

    private static String enc(String s) throws IOException {
        return URLEncoder.encode(s, "UTF-8");
    }

    private static HttpURLConnection open(String url, String method) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(CONNECT_MS);
        c.setReadTimeout(READ_MS);
        c.setUseCaches(false);
        return c;
    }

    private static void writeField(OutputStream out, String boundary, String name, String value) throws IOException {
        out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + name + "\"\r\n\r\n" + value + "\r\n")
                .getBytes(StandardCharsets.UTF_8));
    }

    private static JSONObject readJson(HttpURLConnection c) throws IOException {
        int status = c.getResponseCode();
        InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
        String body = "";
        if (in != null) {
            try (InputStream is = in; ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
                body = bos.toString("UTF-8");
            }
        }
        try {
            JSONObject json = body.isEmpty() ? new JSONObject() : new JSONObject(body);
            if (status >= 400) {
                JSONObject err = json.optJSONObject("error");
                throw new CloudinaryException(err == null ? "HTTP " + status : err.optString("message", "HTTP " + status), status);
            }
            return json;
        } catch (JSONException e) {
            throw new CloudinaryException("Unexpected response (HTTP " + status + ")", e);
        } finally {
            c.disconnect();
        }
    }
}
