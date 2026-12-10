package com.seedpouch.util;

import com.seedpouch.platform.SeedPouchPlatform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VineBlock;

public final class SeedFilter {
    public enum Category {
        ALL("All"),
        SEEDS("Seeds"),
        SAPLINGS("Saplings"),
        OTHER("Other");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public static final TagKey<Item> C_SEEDS = tag("c", "seeds");
    public static final TagKey<Item> FORGE_SEEDS = tag("forge", "seeds");
    public static final TagKey<Item> C_SAPLINGS = tag("c", "saplings");
    public static final TagKey<Item> C_MUSHROOMS = tag("c", "mushrooms");
    public static final TagKey<Item> FORGE_MUSHROOMS = tag("forge", "mushrooms");
    public static final TagKey<Item> C_CROPS = tag("c", "crops");
    public static final TagKey<Item> FORGE_CROPS = tag("forge", "crops");
    public static final TagKey<Item> EXTRA_ALLOWED = tag(SeedPouchPlatform.MOD_ID, "extra_allowed");

    private SeedFilter() {}

    private static TagKey<Item> tag(String ns, String path) {
        return TagKey.create(Registries.ITEM, new ResourceLocation(ns, path));
    }

    public static boolean isAllowed(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.getItem() == SeedPouchPlatform.seedPouch()) return false;

        if (stack.is(C_SEEDS) || stack.is(FORGE_SEEDS) || stack.is(ItemTags.SAPLINGS) || stack.is(C_SAPLINGS)
                || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS) || stack.is(C_MUSHROOMS) || stack.is(FORGE_MUSHROOMS)
                || stack.is(C_CROPS) || stack.is(FORGE_CROPS) || stack.is(EXTRA_ALLOWED)) {
            return true;
        }

        if (stack.getItem() instanceof BlockItem bi) {
            Block b = bi.getBlock();
            if (b instanceof BushBlock || b instanceof CropBlock || b instanceof SaplingBlock
                    || b instanceof StemBlock || b instanceof VineBlock || b instanceof SugarCaneBlock
                    || b instanceof BambooStalkBlock || b instanceof CactusBlock
                    || b instanceof CocoaBlock || b instanceof NetherWartBlock) {
                return true;
            }
        }

        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.contains("seed") || path.contains("sapling") || path.contains("spore")
                || path.contains("bulb") || path.contains("sprout") || path.contains("kernel");
    }

    public static Category categorize(ItemStack stack) {
        if (stack.is(ItemTags.SAPLINGS) || stack.is(C_SAPLINGS)) {
            return Category.SAPLINGS;
        }
        if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof SaplingBlock) {
            return Category.SAPLINGS;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.contains("sapling")) {
            return Category.SAPLINGS;
        }
        if (stack.is(C_SEEDS) || stack.is(FORGE_SEEDS) || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                || path.contains("seed") || path.contains("spore") || path.contains("kernel")) {
            return Category.SEEDS;
        }
        return Category.OTHER;
    }
}
