package com.seedpouch.network;

import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.platform.SeedPouchPlatform;
import com.seedpouch.util.SeedFilter;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public record PouchActionPayload(int action, String itemId, int amount, boolean offhand) implements CustomPacketPayload {
    public static final int ACTION_SELECT = 0;
    public static final int ACTION_WITHDRAW = 1;
    public static final int ACTION_DEPOSIT_ALL = 2;
    public static final int ACTION_TOGGLE_AUTO = 3;

    public static final Type<PouchActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SeedPouchPlatform.MOD_ID, "pouch_action"));

    public static final StreamCodec<ByteBuf, PouchActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, PouchActionPayload::action,
            ByteBufCodecs.STRING_UTF8, PouchActionPayload::itemId,
            ByteBufCodecs.INT, PouchActionPayload::amount,
            ByteBufCodecs.BOOL, PouchActionPayload::offhand,
            PouchActionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(PouchActionPayload payload, ServerPlayer player) {
        if (player == null) return;

        ItemStack pouch = findHeldPouch(player, payload.offhand());
        if (pouch.isEmpty()) return;

        SeedPouchData data = SeedPouchItem.getData(pouch);

        switch (payload.action()) {
            case ACTION_SELECT -> {
                if (data.counts().containsKey(payload.itemId())) {
                    SeedPouchItem.setData(pouch, data.withSelected(payload.itemId()));
                }
            }
            case ACTION_WITHDRAW -> {
                int available = data.counts().getOrDefault(payload.itemId(), 0);
                int take = Math.min(available, Math.max(1, Math.min(64, payload.amount())));
                Item item = SeedPouchData.resolveItem(payload.itemId());
                if (take > 0 && item != Items.AIR) {
                    ItemStack out = new ItemStack(item, take);
                    if (!player.getInventory().add(out)) {
                        player.drop(out, false);
                    }
                    SeedPouchItem.setData(pouch, data.withRemoved(payload.itemId(), take));
                }
            }
            case ACTION_DEPOSIT_ALL -> {
                SeedPouchData cur = data;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    ItemStack slot = player.getInventory().getItem(i);
                    if (SeedFilter.isAllowed(slot)) {
                        var res = cur.withAdded(slot.getItem(), slot.getCount());
                        if (res.accepted() > 0) {
                            cur = res.data();
                            slot.shrink(res.accepted());
                        }
                    }
                }
                SeedPouchItem.setData(pouch, cur);
            }
            case ACTION_TOGGLE_AUTO -> {
                SeedPouchItem.setData(pouch, data.withAutoPickup(!data.autoPickup()));
            }
            default -> {}
        }
    }

    private static ItemStack findHeldPouch(ServerPlayer player, boolean preferOffhand) {
        InteractionHand first = preferOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        InteractionHand second = preferOffhand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack firstStack = player.getItemInHand(first);
        if (firstStack.getItem() instanceof SeedPouchItem) return firstStack;
        ItemStack secondStack = player.getItemInHand(second);
        if (secondStack.getItem() instanceof SeedPouchItem) return secondStack;
        return ItemStack.EMPTY;
    }
}
