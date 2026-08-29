package com.nexusai.bot;

import org.bukkit.Location;

public interface BotBody {
    String name();
    boolean isSpawned();
    void spawn(Location location);
    void despawn();
    void moveToward(Location location);
    void lookAt(Location location);
    void speak(String text);
    Location location();
    String providerName();
}
