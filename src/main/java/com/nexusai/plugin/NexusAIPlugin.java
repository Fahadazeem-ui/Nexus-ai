package com.nexusai.plugin;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Server-side companion for NexusAI's client bot.
 *
 * This plugin does not create the fake player itself. The real player-like
 * client lives in bot/. The plugin gives the backend trusted server-side
 * context/events and provides admin status commands.
 */
public final class NexusAIPlugin extends JavaPlugin implements Listener {
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    private String backendUrl;
    private String sharedSecret;
    private boolean bridgeEnabled;
    private int heartbeatSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadBridgeConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("NexusAI server companion enabled. Backend bridge=" + bridgeEnabled);
        long period = heartbeatSeconds * 20L;
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, this::sendHeartbeat, 40L, period);
    }

    @Override public void onDisable() { getLogger().info("NexusAI server companion disabled."); }

    @EventHandler public void onJoin(PlayerJoinEvent event) { sendEvent("player_join", event.getPlayer()); }
    @EventHandler public void onQuit(PlayerQuitEvent event) { sendEvent("player_quit", event.getPlayer()); }

    private void reloadBridgeConfig() {
        reloadConfig();
        backendUrl = getConfig().getString("backend.url", "http://localhost:3000").replaceAll("/$", "");
        sharedSecret = getConfig().getString("backend.shared-secret", "");
        bridgeEnabled = getConfig().getBoolean("backend.enabled", true);
        heartbeatSeconds = Math.max(5, getConfig().getInt("backend.heartbeat-seconds", 15));
    }

    private void sendHeartbeat() {
        if (!bridgeEnabled || sharedSecret.isBlank()) return;
        post("/v1/server/heartbeat", baseServerJson("heartbeat", null));
    }

    private void sendEvent(String event, Player player) {
        if (!bridgeEnabled || sharedSecret.isBlank()) return;
        post("/v1/server/heartbeat", baseServerJson(event, player));
    }

    private String baseServerJson(String event, Player eventPlayer) {
        StringBuilder json = new StringBuilder(2048);
        json.append('{');
        field(json, "server", Bukkit.getServer().getName()).append(',');
        field(json, "version", Bukkit.getVersion()).append(',');
        field(json, "event", event).append(',');
        json.append("\"online\":").append(Bukkit.getOnlinePlayers().size()).append(',');
        json.append("\"maxPlayers\":").append(Bukkit.getMaxPlayers()).append(',');
        long worldTime = Bukkit.getWorlds().isEmpty() ? 0L : Bukkit.getWorlds().get(0).getFullTime();
        json.append("\"worldTime\":").append(worldTime).append(',');
        String weather = Bukkit.getWorlds().isEmpty() ? "UNKNOWN" :
                (Bukkit.getWorlds().get(0).hasStorm() ? (Bukkit.getWorlds().get(0).isThundering() ? "THUNDER" : "RAIN") : "CLEAR");
        field(json, "weather", weather).append(',');
        json.append("\"players\":[");
        boolean first = true;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!first) json.append(',');
            first = false;
            json.append(playerJson(player));
        }
        json.append(']');
        if (eventPlayer != null) json.append(',').append("\"player\":").append(playerJson(eventPlayer));
        json.append('}');
        return json.toString();
    }

    private String playerJson(Player player) {
        Location l = player.getLocation();
        StringBuilder json = new StringBuilder(256).append('{');
        field(json, "name", player.getName()).append(',');
        field(json, "world", l.getWorld() == null ? "" : l.getWorld().getName()).append(',');
        json.append("\"x\":").append(round(l.getX())).append(',');
        json.append("\"y\":").append(round(l.getY())).append(',');
        json.append("\"z\":").append(round(l.getZ())).append(',');
        json.append("\"health\":").append(round(player.getHealth())).append(',');
        json.append("\"food\":").append(player.getFoodLevel());
        return json.append('}').toString();
    }

    private StringBuilder field(StringBuilder json, String key, String value) {
        return json.append('"').append(escape(key)).append("\":\"").append(escape(value)).append('"');
    }

    private String escape(String value) {
        return String.valueOf(value).replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private double round(double value) { return Math.round(value * 10.0) / 10.0; }

    private void post(String path, String body) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(backendUrl + path))
                    .timeout(Duration.ofSeconds(5))
                    .header("content-type", "application/json")
                    .header("authorization", "Bearer " + sharedSecret)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            http.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                    .exceptionally(error -> { getLogger().fine("Backend bridge unavailable: " + error.getMessage()); return null; });
        } catch (Exception ignored) { }
    }

    @Override
    public boolean onCommand(org.bukkit.command.CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("nexusai")) return false;
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage("NexusAI companion: ONLINE");
            sender.sendMessage("Backend bridge: " + (bridgeEnabled ? "ENABLED" : "DISABLED") + " -> " + backendUrl);
            sender.sendMessage("Online players: " + Bukkit.getOnlinePlayers().size());
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            reloadBridgeConfig();
            sender.sendMessage("NexusAI config reloaded.");
            return true;
        }
        sender.sendMessage("Usage: /nexusai [status|reload]");
        return true;
    }
}
