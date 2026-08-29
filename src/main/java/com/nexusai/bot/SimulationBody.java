package com.nexusai.bot;

import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

public final class SimulationBody implements BotBody {
    private final JavaPlugin plugin; private final String name; private Location loc; private boolean spawned;
    public SimulationBody(JavaPlugin p,String n){plugin=p;name=n;}
    public String name(){return name;} public boolean isSpawned(){return spawned;}
    public void spawn(Location l){loc=l.clone();spawned=true;plugin.getLogger().warning("NexusAI body is in SIMULATION mode; no real fake-player packets are created by the core plugin.");}
    public void despawn(){spawned=false;} public void moveToward(Location l){if(loc!=null)loc.setDirection(l.toVector().subtract(loc.toVector()));} public void lookAt(Location l){if(loc!=null)loc.setDirection(l.toVector().subtract(loc.toVector()));}
    public void speak(String t){plugin.getServer().broadcastMessage("<"+name+"> "+t);} public Location location(){return loc==null?null:loc.clone();} public String providerName(){return "simulation";}
}
