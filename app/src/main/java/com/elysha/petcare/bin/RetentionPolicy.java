package com.elysha.petcare.bin;

import java.util.Date;

/** How long a deleted record stays in the Recycle Bin, and what "expired" means. */
public final class RetentionPolicy {
    public static final int RETENTION_DAYS = 30;
    static final long DAY_MS = 24L * 3600_000L;

    private RetentionPolicy() {
    }

    /** The moment a record deleted at {@code deletedAt} may be removed for good. */
    public static Date expireAt(Date deletedAt) {
        return new Date(deletedAt.getTime() + RETENTION_DAYS * DAY_MS);
    }

    /** False for a record that is not in the bin (no expiry date). */
    public static boolean isExpired(Date expireAt, Date now) {
        return expireAt != null && !expireAt.after(now);
    }

    /** Whole days left, rounded up: 30 right after deleting, 1 on the last day, 0 when expired. */
    public static int daysLeft(Date expireAt, Date now) {
        if (expireAt == null || isExpired(expireAt, now)) return 0;
        long ms = expireAt.getTime() - now.getTime();
        return (int) ((ms + DAY_MS - 1) / DAY_MS);
    }
}
