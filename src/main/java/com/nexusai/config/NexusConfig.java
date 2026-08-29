package com.nexusai.config;

import org.bukkit.plugin.java.JavaPlugin;

public record NexusConfig(
        String botName, boolean enabled, boolean spawnOnStart,
        String world, double x, double y, double z, float yaw, float pitch,
        boolean discloseAi, long routineTickPeriod, long decisionCooldownMs,
        double friendliness, double aggression, double greed, double curiosity,
        double bravery, double humor, double sociability, double patience, String style,
        boolean backendEnabled, String backendUrl, String sharedSecret,
        int connectTimeoutMs, int requestTimeoutMs, int maxRetries,
        String aiModel, int maxOutputTokens, double temperature, int minEventPriority,
        int maxActionDistance, boolean allowCommands, boolean allowEconomy,
        boolean allowBuilding, boolean allowCombat, boolean allowMining,
        int maxShortTermEvents, int maxLongTermFacts, long autosaveSeconds) {

    public static NexusConfig load(JavaPlugin p) {
        var c = p.getConfig();
        return new NexusConfig(
                c.getString("bot.name", "Nexus"), c.getBoolean("bot.enabled", true), c.getBoolean("bot.spawn-on-start", false),
                c.getString("bot.world", "world"), c.getDouble("bot.x", 0.5), c.getDouble("bot.y", 80), c.getDouble("bot.z", 0.5),
                (float)c.getDouble("bot.yaw", 0), (float)c.getDouble("bot.pitch", 0), c.getBoolean("bot.disclose-ai", true),
                c.getLong("bot.routine-tick-period", 40), c.getLong("bot.decision-cooldown-ms", 1500),
                c.getDouble("personality.friendliness", .65), c.getDouble("personality.aggression", .30), c.getDouble("personality.greed", .45),
                c.getDouble("personality.curiosity", .80), c.getDouble("personality.bravery", .40), c.getDouble("personality.humor", .75),
                c.getDouble("personality.sociability", .70), c.getDouble("personality.patience", .55), c.getString("personality.style", "casual-gamer"),
                c.getBoolean("backend.enabled", true), c.getString("backend.url", "http://localhost:3000"), c.getString("backend.shared-secret", "CHANGE_ME"),
                c.getInt("backend.connect-timeout-ms",1500), c.getInt("backend.request-timeout-ms",8000), c.getInt("backend.max-retries",2),
                c.getString("ai.model", "openai/gpt-oss-20b"), c.getInt("ai.max-output-tokens",256), c.getDouble("ai.temperature",.7), c.getInt("ai.min-event-priority",50),
                c.getInt("safety.max-action-distance",32), c.getBoolean("safety.allow-command-execution",false), c.getBoolean("safety.allow-economy",false),
                c.getBoolean("safety.allow-building",true), c.getBoolean("safety.allow-combat",true), c.getBoolean("safety.allow-mining",true),
                c.getInt("memory.max-short-term-events",20), c.getInt("memory.max-long-term-facts",100), c.getLong("memory.autosave-seconds",30));
    }
    public String personalitySummary() { return "friendliness="+friendliness+", aggression="+aggression+", greed="+greed+", curiosity="+curiosity+", bravery="+bravery+", humor="+humor+", sociability="+sociability+", patience="+patience+", style="+style; }
}
