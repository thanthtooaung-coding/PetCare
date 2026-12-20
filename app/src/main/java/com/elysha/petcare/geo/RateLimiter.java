package com.elysha.petcare.geo;

/** Makes sure two calls are at least {@code minGapMs} apart (public Nominatim allows one request per second). */
public final class RateLimiter {
    public interface Clock {
        long now();

        void sleep(long ms) throws InterruptedException;
    }

    private static final Clock SYSTEM = new Clock() {
        @Override public long now() { return System.nanoTime() / 1_000_000L; }
        @Override public void sleep(long ms) throws InterruptedException { Thread.sleep(ms); }
    };

    private final long minGapMs;
    private final Clock clock;
    private long last = Long.MIN_VALUE;

    public RateLimiter(long minGapMs) {
        this(minGapMs, SYSTEM);
    }

    public RateLimiter(long minGapMs, Clock clock) {
        this.minGapMs = minGapMs;
        this.clock = clock;
    }

    /** Blocks until a request may be made, then records it. */
    public synchronized void acquire() throws InterruptedException {
        if (last != Long.MIN_VALUE) {
            long wait = minGapMs - (clock.now() - last);
            if (wait > 0) clock.sleep(wait);
        }
        last = clock.now();
    }
}
