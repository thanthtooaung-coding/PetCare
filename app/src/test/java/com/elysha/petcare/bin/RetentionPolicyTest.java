package com.elysha.petcare.bin;

import static org.junit.Assert.*;

import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

public class RetentionPolicyTest {
    private static final Date DELETED = Date.from(Instant.parse("2026-12-15T10:00:00Z"));

    @Test public void expiresExactlyThirtyDaysLaterAlsoAcrossAYearEnd() {
        assertEquals(Date.from(Instant.parse("2027-01-14T10:00:00Z")), RetentionPolicy.expireAt(DELETED));
    }

    @Test public void isExpiredOnlyFromTheExactMomentOn() {
        Date expire = RetentionPolicy.expireAt(DELETED);
        assertFalse(RetentionPolicy.isExpired(expire, new Date(expire.getTime() - 1)));
        assertTrue(RetentionPolicy.isExpired(expire, expire));
    }

    @Test public void aRestoredRecordHasNoExpiryAndIsNeverExpired() {
        assertFalse(RetentionPolicy.isExpired(null, new Date(Long.MAX_VALUE)));
    }

    @Test public void daysLeftCountsDownFromThirtyToZero() {
        Date expire = RetentionPolicy.expireAt(DELETED);
        assertEquals(30, RetentionPolicy.daysLeft(expire, DELETED));
        assertEquals(29, RetentionPolicy.daysLeft(expire, new Date(DELETED.getTime() + RetentionPolicy.DAY_MS)));
        assertEquals(1, RetentionPolicy.daysLeft(expire, new Date(expire.getTime() - 1)));
        assertEquals(0, RetentionPolicy.daysLeft(expire, expire));
    }

    @Test public void deletingAgainGetsNewDates() {
        Date later = new Date(DELETED.getTime() + 5 * RetentionPolicy.DAY_MS);
        Map<String, Object> second = SoftDelete.mark(later, null);
        assertEquals(later, second.get(SoftDelete.DELETED_AT));
        assertEquals(RetentionPolicy.expireAt(later), second.get(SoftDelete.EXPIRE_AT));
    }

    @Test public void onlyRecordsTakenAlongByAPetNameThatPet() {
        assertFalse(SoftDelete.mark(DELETED, null).containsKey(SoftDelete.DELETED_WITH));
        assertEquals("p1", SoftDelete.mark(DELETED, "p1").get(SoftDelete.DELETED_WITH));
    }

    @Test public void restoringRemovesAllThreeFields() {
        assertEquals(new java.util.HashSet<>(java.util.Arrays.asList("deletedAt", "expireAt", "deletedWith")), SoftDelete.clear().keySet());
    }
}
