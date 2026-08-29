package com.nexusai;

import com.nexusai.ai.AiDecisionEngine;
import com.nexusai.ai.BackendClient;
import com.nexusai.ai.DecisionRequest;
import com.nexusai.ai.DecisionResponse;
import com.nexusai.ai.Intent;
import com.nexusai.bot.BotManager;
import com.nexusai.config.NexusConfig;
import com.nexusai.memory.MemoryStore;
import com.nexusai.world.EventAggregator;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

public final class NexusPlugin extends JavaPlugin {
    private NexusConfig config;
    private MemoryStore memory;
    private BackendClient backend;
    private BotManager botManager;
    private AiDecisionEngine brain;
    private EventAggregator events;

    @Override public void onEnable() {
        saveDefaultConfig();
        config = NexusConfig.load(this);
        memory = new MemoryStore(this);
        backend = new BackendClient(config);
        brain = new AiDecisionEngine(config, backend, memory);
        botManager = new BotManager(this, config, memory, brain);
        events = new EventAggregator(this, botManager, config);
        Bukkit.getPluginManager().registerEvents(events, this);
        getCommand("nexus").setExecutor(new com.nexusai.command.NexusCommand(this));
        botManager.start();
        getLogger().info("NexusAI enabled. Bot body provider: " + botManager.bodyProviderName());
    }

    @Override public void onDisable() {
        if (botManager != null) botManager.shutdown();
        if (backend != null) backend.close();
        if (memory != null) memory.save();
    }

    public NexusConfig config() { return config; }
    public MemoryStore memory() { return memory; }
    public BotManager botManager() { return botManager; }
    public AiDecisionEngine brain() { return brain; }

    public CompletableFuture<DecisionResponse> think(String actor, String text) {
        return brain.decide(new DecisionRequest(actor, text, botManager.snapshot()));
    }

    public void reloadNexus() {
        reloadConfig();
        config = NexusConfig.load(this);
        getLogger().info("NexusAI configuration reloaded. Restart recommended for backend/body changes.");
    }
}
