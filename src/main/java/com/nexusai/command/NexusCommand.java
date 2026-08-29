package com.nexusai.command;

import com.nexusai.NexusPlugin; import org.bukkit.command.*; import org.bukkit.entity.Player;

public final class NexusCommand implements CommandExecutor {
    private final NexusPlugin p; public NexusCommand(NexusPlugin p){this.p=p;}
    public boolean onCommand(CommandSender s,Command cmd,String label,String[] a){
        if(a.length==0){s.sendMessage("/nexus status|spawn|despawn|think <message>|reload");return true;}
        switch(a[0].toLowerCase()){
            case "status" -> s.sendMessage(p.botManager().status());
            case "spawn" -> {try{p.botManager().spawn();s.sendMessage("Nexus spawned.");}catch(Exception e){s.sendMessage("Spawn failed: "+e.getMessage());}}
            case "despawn" -> {p.botManager().despawn();s.sendMessage("Nexus despawned.");}
            case "reload" -> {p.reloadNexus();s.sendMessage("Config reloaded; restart recommended for structural changes.");}
            case "think" -> {String msg=String.join(" ",java.util.Arrays.copyOfRange(a,1,a.length)); if(msg.isBlank()){s.sendMessage("Usage: /nexus think <message>");return true;} p.think(s.getName(),msg).thenAccept(d->p.getServer().getScheduler().runTask(p,()->s.sendMessage("AI "+d.intent()+": "+d.text()+" ["+d.confidence()+"]")));}
            default -> s.sendMessage("Unknown subcommand.");
        } return true;
    }
}
