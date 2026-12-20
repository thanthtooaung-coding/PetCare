package com.elysha.petcare.map;

import static org.junit.Assert.*;

import org.json.JSONObject;
import org.junit.Test;

public class MapStyleProviderTest {
    @Test public void rasterStyleIsValidJsonWithTheTileUrlAndAttribution() throws Exception {
        String json = MapStyleProvider.rasterStyleJson("https://tile.example.org/{z}/{x}/{y}.png", "\u00a9 OpenStreetMap contributors");
        JSONObject o = new JSONObject(json);
        assertEquals(8, o.getInt("version"));
        JSONObject src = o.getJSONObject("sources").getJSONObject("base");
        assertEquals("raster", src.getString("type"));
        assertEquals("https://tile.example.org/{z}/{x}/{y}.png", src.getJSONArray("tiles").getString(0));
        assertTrue(src.getString("attribution").contains("OpenStreetMap"));
        assertEquals("base", o.getJSONArray("layers").getJSONObject(0).getString("id"));
    }

    @Test public void quotesInConfigCannotBreakTheStyle() throws Exception {
        String json = MapStyleProvider.rasterStyleJson("https://t.example/{z}/{x}/{y}.png?k=a\"b", "a \"quoted\" credit");
        assertEquals("a \"quoted\" credit",
                new JSONObject(json).getJSONObject("sources").getJSONObject("base").getString("attribution"));
    }
}
