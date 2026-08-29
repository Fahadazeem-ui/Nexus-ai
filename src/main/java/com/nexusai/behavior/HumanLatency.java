package com.nexusai.behavior;

import java.util.concurrent.ThreadLocalRandom;

/** Adds bounded, configurable human-like response delay without blocking a server thread. */
public final class HumanLatency {
    private HumanLatency() {}
    public static int forIntent(String intent, int aiDelay) {
        int base = Math.max(0, aiDelay);
        int jitter = ThreadLocalRandom.current().nextInt(120, 650);
        if ("CHAT".equalsIgnoreCase(intent)) return Math.min(5000, base + jitter);
        return Math.min(6000, base + jitter / 2);
    }
}
