package com.nexusai.world;

import com.nexusai.bot.BotManager; import com.nexusai.config.NexusConfig; import org.bukkit.event.*; import org.bukkit.event.player.AsyncPlayerChatEvent; import org.bukkit.plugin.java.JavaPlugin; import java.util.Locale;

public final class EventAggregator implements Listener {
    private final JavaPlugin p; private final BotManager bot; private final NexusConfig c;
    public EventAggregator(JavaPlugin p,BotManager b,NexusConfig c){this.p=p;bot=b;this.c=c;}
    @EventHandler public void chat(AsyncPlayerChatEvent e){ String msg=e.getMessage(); String low=msg.toLowerCase(Locale.ROOT); if(!low.contains(c.botName().toLowerCase(Locale.ROOT)))return; String actor=e.getPlayer().getName(); bot.onPlayerChat(actor, msg); }
}
