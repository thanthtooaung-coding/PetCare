package com.elysha.petcare.sensors;

import static org.junit.Assert.*;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

public class ShakeDetectorTest {
    private static final float STRONG = 3.2f * 9.80665f;   // above the 2.7 g threshold
    private static final float GENTLE = 1.5f * 9.80665f;   // below it

    private final AtomicInteger shakes = new AtomicInteger();
    private final ShakeDetector d = new ShakeDetector(shakes::incrementAndGet);

    private void jerk(long t) {
        d.onSample(STRONG, 0, 0, t);
    }

    @Test public void threeStrongJerksInsideWindowTriggerOnce() {
        jerk(1000);
        jerk(1250);
        assertEquals(0, shakes.get());
        jerk(1500);
        assertEquals(1, shakes.get());
    }

    @Test public void gentleMovementIsIgnored() {
        for (int i = 0; i < 20; i++) d.onSample(GENTLE, 0, 0, 1000 + i * 200L);
        assertEquals(0, shakes.get());
    }

    @Test public void slowJerksOutsideWindowDoNotAccumulate() {
        jerk(1000);
        jerk(2000);
        jerk(3000);
        assertEquals(0, shakes.get());
    }

    @Test public void cooldownSuppressesRepeatedShakes() {
        jerk(1000); jerk(1200); jerk(1400);
        assertEquals(1, shakes.get());
        jerk(1600); jerk(1800); jerk(2000);     // still in the 3 s cooldown
        assertEquals(1, shakes.get());
        jerk(4600); jerk(4800); jerk(5000);     // cooldown over
        assertEquals(2, shakes.get());
    }

    @Test public void jerksCloserThanMinimumGapCountOnce() {
        jerk(1000);
        jerk(1020);
        jerk(1040);
        assertEquals(0, shakes.get());
    }

    @Test public void resetClearsPartialShake() {
        jerk(1000); jerk(1200);
        d.reset();
        jerk(1400);
        assertEquals(0, shakes.get());
    }
}
