package com.nexusai.planning;

import com.nexusai.bot.BotBody;
import org.bukkit.Location;

/** Adapter boundary for a real navigation library or custom voxel A*. */
public final class PathfindingController {
    private final BotBody body;
    public PathfindingController(BotBody body){this.body=body;}
    public void goTo(Location target){ if(target!=null) body.moveToward(target); }
}
