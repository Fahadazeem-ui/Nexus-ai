package com.nexusai.bot;

import com.nexusai.ai.*; import com.nexusai.behavior.HumanLatency; import com.nexusai.config.NexusConfig; import com.nexusai.memory.MemoryStore; import com.nexusai.memory.RelationshipStore; import com.nexusai.world.WorldSnapshot; import org.bukkit.*; import org.bukkit.plugin.java.JavaPlugin; import java.util.concurrent.atomic.AtomicLong;

public final class BotManager {
    private final JavaPlugin p; private final NexusConfig c; private final MemoryStore memory; private final AiDecisionEngine brain; private final BotBody body; private final AtomicLong lastDecision=new AtomicLong(0); private final RelationshipStore relationships=new RelationshipStore(); private int task=-1;
    public BotManager(JavaPlugin p,NexusConfig c,MemoryStore m,AiDecisionEngine b){this.p=p;this.c=c;this.memory=m;this.brain=b;this.body=new SimulationBody(p,c.botName());}
    public void start(){ if(c.spawnOnStart())spawn(); task=Bukkit.getScheduler().scheduleSyncRepeatingTask(p,this::tick,c.routineTickPeriod(),c.routineTickPeriod()); Bukkit.getScheduler().runTaskTimer(p,memory::save,c.autosaveSeconds()*20L,c.autosaveSeconds()*20L); }
    private void tick(){ if(!c.enabled()||!body.isSpawned())return; long now=System.currentTimeMillis(); if(now-lastDecision.get()<c.decisionCooldownMs())return; lastDecision.set(now); }
    public void spawn(){World w=Bukkit.getWorld(c.world()); if(w==null)throw new IllegalStateException("World not found: "+c.world()); body.spawn(new Location(w,c.x(),c.y(),c.z(),c.yaw(),c.pitch()));}
    public void despawn(){body.despawn();}
    public void shutdown(){ if(task!=-1){ Bukkit.getScheduler().cancelTask(task); task=-1; } despawn(); }
    public String bodyProviderName(){return body.providerName();}
    public void onPlayerChat(String player, String message){
        if(!body.isSpawned()) return;
        long now=System.currentTimeMillis();
        if(now-lastDecision.get()<c.decisionCooldownMs()) return;
        lastDecision.set(now);
        relationships.observePositive(player);
        brain.decide(new DecisionRequest(player, message, snapshot())).thenAccept(d -> p.getServer().getScheduler().runTask(p, () -> {
            int delay=HumanLatency.forIntent(d.intent().name(), d.delayMs());
            p.getServer().getScheduler().runTaskLater(p, () -> { if(body.isSpawned() && d.text()!=null && !d.text().isBlank()) body.speak(d.text()); }, Math.max(1, delay/50L));
        }));
    }
    public String status(){return "spawned="+body.isSpawned()+", provider="+body.providerName()+", backend="+brain.backendState()+", loc="+(body.location()==null?"-":body.location().getBlockX()+","+body.location().getBlockY()+","+body.location().getBlockZ());}
    public String snapshot(){return WorldSnapshot.forBot(body, memory.recent(10));}
}
