package com.nexusai.behavior;

import com.nexusai.ai.DecisionResponse;
import com.nexusai.ai.Intent;

/** Deterministic fallback brain used when the remote backend is unavailable. */
public final class LocalBrain {
    public DecisionResponse reply(String message) {
        String m = message.toLowerCase();
        if (m.contains("hello") || m.contains("hi ") || m.equals("hi"))
            return new DecisionResponse(Intent.CHAT, null, "yo 👋 what’s up?", 900, .2, "local-greeting");
        if (m.contains("where are you"))
            return new DecisionResponse(Intent.CHAT, null, "around spawn rn", 1000, .2, "local-location");
        return new DecisionResponse(Intent.CHAT, null, "gimme a sec lol", 1200, .1, "local-fallback");
    }
}
