package com.nexusai.ai;

import com.nexusai.config.NexusConfig;

public final class ActionValidator {
    private final NexusConfig config;
    public ActionValidator(NexusConfig config) { this.config = config; }
    public DecisionResponse validate(DecisionResponse d) {
        if (d == null) return DecisionResponse.fallback("Give me a sec.");
        if (d.text() != null && d.text().length() > 240) return new DecisionResponse(d.intent(), d.targetPlayer(), d.text().substring(0,240), d.delayMs(), Math.min(d.confidence(),.5), "text-clamped");
        if (d.intent()==Intent.TRADE && !config.allowEconomy()) return new DecisionResponse(Intent.CHAT, d.targetPlayer(), "Can't trade right now.", d.delayMs(), .1, "economy-disabled");
        if (d.intent()==Intent.BUILD && !config.allowBuilding()) return new DecisionResponse(Intent.IDLE, null, "", 1000, .1, "building-disabled");
        if (d.intent()==Intent.DEFEND && !config.allowCombat()) return new DecisionResponse(Intent.FLEE, null, "Nope.", 1000, .1, "combat-disabled");
        if (d.intent()==Intent.MINE && !config.allowMining()) return new DecisionResponse(Intent.IDLE, null, "", 1000, .1, "mining-disabled");
        return d;
    }
}
