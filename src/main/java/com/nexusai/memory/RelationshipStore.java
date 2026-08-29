package com.nexusai.memory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RelationshipStore {
    private final Map<String, Relationship> map = new ConcurrentHashMap<>();
    public Relationship get(String player){ return map.computeIfAbsent(player, k -> new Relationship(0,0,0)); }
    public void observePositive(String player){ update(player, 2, 1, 0); }
    public void observeNegative(String player){ update(player, -2, 0, 1); }
    private void update(String p,int trust,int friendship,int conflict){ map.compute(p,(k,v)->new Relationship(clamp(v.trust+trust),clamp(v.friendship+friendship),clamp(v.conflict+conflict))); }
    private int clamp(int x){return Math.max(0,Math.min(100,x));}
    public record Relationship(int trust,int friendship,int conflict){}
}
