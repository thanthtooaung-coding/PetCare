package com.elysha.petcare.geo;

import static org.junit.Assert.*;

import org.json.JSONException;
import org.junit.Test;

import java.util.List;

public class NominatimParserTest {
    @Test public void parsesSearchResultsWithStringCoordinates() throws Exception {
        String json = "[{\"lat\":\"16.8409\",\"lon\":\"96.1735\",\"display_name\":\"Yangon, Myanmar\"},"
                + "{\"lat\":\"-33.86\",\"lon\":\"151.21\",\"display_name\":\"Sydney\"}]";
        List<GeoResult> r = NominatimParser.parseSearch(json);
        assertEquals(2, r.size());
        assertEquals("Yangon, Myanmar", r.get(0).displayName);
        assertEquals(16.8409, r.get(0).latitude, 1e-9);
        assertEquals(151.21, r.get(1).longitude, 1e-9);
    }

    @Test public void theSameAddressIsListedOnce() throws Exception {
        String json = "[{\"lat\":\"16.7983\",\"lon\":\"96.1496\",\"display_name\":\"Shwedagon Pagoda, Yangon\"},"
                + "{\"lat\":\"16.7985\",\"lon\":\"96.1499\",\"display_name\":\"Shwedagon Pagoda, Yangon\"},"
                + "{\"lat\":\"16.84\",\"lon\":\"96.17\",\"display_name\":\"Yangon\"}]";
        java.util.List<GeoResult> r = NominatimParser.parseSearch(json);
        assertEquals(2, r.size());
        assertEquals(16.7983, r.get(0).latitude, 0);
    }

    @Test public void emptyArrayMeansNoResults() throws Exception {
        assertTrue(NominatimParser.parseSearch("[]").isEmpty());
    }

    @Test public void entriesWithBadOrOutOfRangeCoordinatesAreSkipped() throws Exception {
        String json = "[{\"lat\":\"abc\",\"lon\":\"1\",\"display_name\":\"bad\"},"
                + "{\"lat\":\"95\",\"lon\":\"1\",\"display_name\":\"too north\"},"
                + "{\"lat\":\"1\",\"lon\":\"2\",\"display_name\":\"\"},"
                + "{\"lat\":\"1\",\"lon\":\"2\",\"display_name\":\"ok\"}]";
        List<GeoResult> r = NominatimParser.parseSearch(json);
        assertEquals(1, r.size());
        assertEquals("ok", r.get(0).displayName);
    }

    @Test public void reverseParsesOneObject() throws Exception {
        GeoResult r = NominatimParser.parseReverse("{\"lat\":\"1.5\",\"lon\":\"2.5\",\"display_name\":\"Somewhere\"}");
        assertEquals("Somewhere", r.displayName);
        assertEquals(2.5, r.longitude, 1e-9);
    }

    @Test public void reverseErrorReplyIsNull() throws Exception {
        assertNull(NominatimParser.parseReverse("{\"error\":\"Unable to geocode\"}"));
    }

    @Test(expected = JSONException.class) public void malformedJsonThrows() throws Exception {
        NominatimParser.parseSearch("<html>not json</html>");
    }
}
