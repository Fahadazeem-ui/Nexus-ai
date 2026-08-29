package com.nexusai.planning;

public final class InventoryPlanner {
    public boolean shouldReturnHome(int usedSlots, int capacity){ return capacity > 0 && usedSlots >= Math.ceil(capacity * 0.90); }
}
