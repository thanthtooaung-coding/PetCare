package com.elysha.petcare.geo;

import static org.junit.Assert.*;

import org.junit.Test;

public class RateLimiterTest {
    private static final class FakeClock implements RateLimiter.Clock {
        long now = 10_000;
        long slept;

        @Override public long now() { return now; }

        @Override public void sleep(long ms) { slept += ms; now += ms; }
    }

    @Test public void firstCallDoesNotWait() throws Exception {
        FakeClock c = new FakeClock();
        new RateLimiter(1100, c).acquire();
        assertEquals(0, c.slept);
    }

    @Test public void backToBackCallsWaitForTheFullGap() throws Exception {
        FakeClock c = new FakeClock();
        RateLimiter r = new RateLimiter(1100, c);
        r.acquire();
        r.acquire();
        assertEquals(1100, c.slept);
    }

    @Test public void onlyTheRemainingTimeIsSlept() throws Exception {
        FakeClock c = new FakeClock();
        RateLimiter r = new RateLimiter(1100, c);
        r.acquire();
        c.now += 400;
        r.acquire();
        assertEquals(700, c.slept);
    }

    @Test public void noWaitWhenEnoughTimeHasPassed() throws Exception {
        FakeClock c = new FakeClock();
        RateLimiter r = new RateLimiter(1100, c);
        r.acquire();
        c.now += 5000;
        r.acquire();
        assertEquals(0, c.slept);
    }
}
