package com.nexusai.ai;

public record DecisionResponse(Intent intent, String targetPlayer, String text, int delayMs, double confidence, String reason) {
    public static DecisionResponse fallback(String text) { return new DecisionResponse(Intent.CHAT, null, text, 1200, 0.0, "fallback"); }
}
