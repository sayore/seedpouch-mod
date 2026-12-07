package com.seedpouch.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record SeedPouchData(Map<String, Integer> counts, String selectedId, boolean autoPickup) {
    public static final int MAX_PER_TYPE = 65536;

    public static final SeedPouchData EMPTY = new SeedPouchData(Map.of(), "", true);

    public static final Codec<SeedPouchData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("counts").forGetter(SeedPouchData::counts),
            Codec.STRING.fieldOf("selected_id").forGetter(SeedPouchData::selectedId),
            Codec.BOOL.fieldOf("auto_pickup").forGetter(SeedPouchData::autoPickup)
    ).apply(inst, SeedPouchData::new));

    public static final StreamCodec<ByteBuf, SeedPouchData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(LinkedHashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.INT), SeedPouchData::counts,
            ByteBufCodecs.STRING_UTF8, SeedPouchData::selectedId,
            ByteBufCodecs.BOOL, SeedPouchData::autoPickup,
            SeedPouchData::new
    );

    public record AddResult(SeedPouchData data, int accepted) {}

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
        return loc != null ? BuiltInRegistries.ITEM.get(loc) : net.minecraft.world.item.Items.AIR;
    }
}
