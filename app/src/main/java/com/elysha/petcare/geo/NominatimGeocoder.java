package com.elysha.petcare.geo;

import android.util.LruCache;

import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Nominatim client following the public usage policy: identifying User-Agent, at most one request per second,
 * results cached, no autocomplete (callers debounce and only search on demand).
 */
public class NominatimGeocoder implements GeocodingService {
    private final String baseUrl;
    private final String userAgent;
    private final RateLimiter limiter = new RateLimiter(1100);
    private final LruCache<String, List<GeoResult>> searchCache = new LruCache<>(40);
    private final LruCache<String, GeoResult> reverseCache = new LruCache<>(40);
    /** Reverse lookups that found nothing, so the same spot is not asked again. */
    private final LruCache<String, Boolean> reverseMisses = new LruCache<>(40);

    public NominatimGeocoder(String baseUrl, String contact) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String ua = "PetCare-Android/1.0 (pet-care practice app)";
        this.userAgent = contact == null || contact.trim().isEmpty() ? ua : ua + " " + contact.trim();
    }

    @Override
    public List<GeoResult> search(String query) throws IOException {
        String q = query == null ? "" : query.trim();
        if (q.length() < 3) return Collections.emptyList();
        String key = q.toLowerCase(Locale.ROOT);
        List<GeoResult> cached = searchCache.get(key);
        if (cached != null) return cached;
        String url = baseUrl + "/search?format=jsonv2&limit=5&q=" + URLEncoder.encode(q, "UTF-8");
        try {
            List<GeoResult> result = NominatimParser.parseSearch(get(url));
            searchCache.put(key, result);
            return result;
        } catch (JSONException e) {
            throw new GeocodingException("Unreadable geocoder reply", e);
        }
    }

    @Override
    public GeoResult reverse(double latitude, double longitude) throws IOException {
        String key = String.format(Locale.US, "%.4f,%.4f", latitude, longitude); // about 11 m
        GeoResult cached = reverseCache.get(key);
        if (cached != null) return cached;
        if (reverseMisses.get(key) != null) return null;
        String url = String.format(Locale.US, "%s/reverse?format=jsonv2&zoom=18&lat=%.6f&lon=%.6f", baseUrl, latitude, longitude);
        try {
            GeoResult r = NominatimParser.parseReverse(get(url));
            if (r != null) reverseCache.put(key, r);
            else reverseMisses.put(key, Boolean.TRUE);
            return r;
        } catch (JSONException e) {
            throw new GeocodingException("Unreadable geocoder reply", e);
        }
    }

    private String get(String url) throws IOException {
        try {
            limiter.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted");
        }
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(10_000);
            c.setReadTimeout(10_000);
            c.setRequestProperty("User-Agent", userAgent);
            c.setRequestProperty("Accept-Language", Locale.getDefault().toLanguageTag());
            int code = c.getResponseCode();
            if (code == 429) throw new GeocodingException("Too many requests", true);
            if (code != 200) throw new GeocodingException("Geocoder returned HTTP " + code, false);
            return read(c.getInputStream());
        } finally {
            c.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            int n;
            while ((n = r.read(buf)) > 0) sb.append(buf, 0, n);
            return sb.toString();
        }
    }
}
