package com.nexusai.world;

import com.nexusai.bot.BotBody;
import org.bukkit.Location;

public final class WorldSnapshot {
    private WorldSnapshot() {}
    public static String forBot(BotBody body, String memory) {
        Location l = body.location();
        return "provider=" + body.providerName() +
                "; spawned=" + body.isSpawned() +
                "; location=" + (l == null ? "unknown" : String.format("%.1f,%.1f,%.1f", l.getX(), l.getY(), l.getZ())) +
                "; memory=" + memory.replace("\n", " | ");
    }
}
