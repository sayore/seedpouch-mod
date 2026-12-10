package com.seedpouch.util;

import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class SeedPouchAutoPickup {
    private SeedPouchAutoPickup() {}

    /**
     * Attempts to absorb a ground item entity into any auto-pickup SeedPouch in the player's inventory.
     * @return true if the entire ground stack was absorbed and the entity was discarded.
     */
    public static boolean tryAbsorb(Player player, ItemEntity itemEntity) {
        if (player == null || player.level().isClientSide || player.isSpectator()) return false;
        if (itemEntity == null || itemEntity.isRemoved() || itemEntity.hasPickUpDelay()) return false;

        ItemStack ground = itemEntity.getItem();
        if (ground.isEmpty() || !SeedFilter.isAllowed(ground)) return false;

        boolean absorbedAny = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack inv = player.getInventory().getItem(i);
            if (inv.getItem() instanceof SeedPouchItem) {
                SeedPouchData data = SeedPouchItem.getData(inv);
                if (!data.autoPickup()) continue;
                var res = data.withAdded(ground.getItem(), ground.getCount());
                if (res.accepted() > 0) {
                    SeedPouchItem.setData(inv, res.data());
                    ground.shrink(res.accepted());
                    absorbedAny = true;
                    if (ground.isEmpty()) {
                        player.level().playSound(null, player.blockPosition(),
                                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
                        itemEntity.discard();
                        return true;
                    }
                }
            }
        }

        if (absorbedAny) {
            itemEntity.setItem(ground);
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
        }
        return false;
    }
}
