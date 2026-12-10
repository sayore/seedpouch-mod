package com.seedpouch.data;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record SeedPouchData(Map<String, Integer> counts, String selectedId, boolean autoPickup) {
    public static final int MAX_PER_TYPE = 65536;
    public static final String NBT_KEY = "SeedPouchData";

    public static final SeedPouchData EMPTY = new SeedPouchData(Map.of(), "", true);

    public record AddResult(SeedPouchData data, int accepted) {}

    public static SeedPouchData fromTag(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) return EMPTY;
        Map<String, Integer> map = new LinkedHashMap<>();
        CompoundTag countsTag = tag.getCompound("Counts");
        for (String key : countsTag.getAllKeys()) {
            int val = countsTag.getInt(key);
            if (val > 0) map.put(key, val);
        }
        String selected = tag.getString("SelectedId");
        boolean auto = !tag.contains("AutoPickup") || tag.getBoolean("AutoPickup");
        return new SeedPouchData(Collections.unmodifiableMap(map), selected, auto);
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        CompoundTag countsTag = new CompoundTag();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() > 0) {
                countsTag.putInt(e.getKey(), e.getValue());
            }
        }
        tag.put("Counts", countsTag);
        tag.putString("SelectedId", selectedId);
        tag.putBoolean("AutoPickup", autoPickup);
        return tag;
    }

    public AddResult withAdded(Item item, int amount) {
        if (amount <= 0) return new AddResult(this, 0);
        String id = BuiltInRegistries.ITEM.getKey(item).toString();
        int cur = counts.getOrDefault(id, 0);
        int space = Math.max(0, MAX_PER_TYPE - cur);
        int accepted = Math.min(amount, space);
        if (accepted <= 0) return new AddResult(this, 0);

        Map<String, Integer> next = new LinkedHashMap<>(counts);
        next.put(id, cur + accepted);
        String nextSel = selectedId.isEmpty() ? id : selectedId;
        return new AddResult(new SeedPouchData(Collections.unmodifiableMap(next), nextSel, autoPickup), accepted);
    }

    public SeedPouchData withRemoved(String id, int amount) {
        if (amount <= 0) return this;
        int cur = counts.getOrDefault(id, 0);
        if (cur <= 0) return this;

        Map<String, Integer> next = new LinkedHashMap<>(counts);
        int rem = cur - amount;
        String nextSel = selectedId;
        if (rem <= 0) {
            next.remove(id);
            if (id.equals(selectedId)) {
                nextSel = next.isEmpty() ? "" : next.keySet().iterator().next();
            }
        } else {
            next.put(id, rem);
        }
        return new SeedPouchData(Collections.unmodifiableMap(next), nextSel, autoPickup);
    }

    public SeedPouchData withSelected(String id) {
        return new SeedPouchData(counts, id, autoPickup);
    }

    public SeedPouchData withAutoPickup(boolean enabled) {
        return new SeedPouchData(counts, selectedId, enabled);
    }

    public long totalItems() {
        long sum = 0;
        for (int v : counts.values()) sum += v;
        return sum;
    }

    public int uniqueTypes() {
        return counts.size();
    }

    public static Item resolveItem(String id) {
        ResourceLocation loc = ResourceLocation.tryParse(id);
        return loc != null ? BuiltInRegistries.ITEM.get(loc) : Items.AIR;
    }
}
