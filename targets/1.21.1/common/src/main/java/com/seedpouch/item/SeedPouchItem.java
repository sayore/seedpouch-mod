package com.seedpouch.item;

import com.seedpouch.data.SeedPouchData;
import com.seedpouch.platform.SeedPouchClientHooks;
import com.seedpouch.platform.SeedPouchPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class SeedPouchItem extends Item {
    public SeedPouchItem(Properties properties) {
        super(properties);
    }

    public static SeedPouchData getData(ItemStack stack) {
        return stack.getOrDefault(SeedPouchPlatform.pouchDataType(), SeedPouchData.EMPTY);
    }

    public static void setData(ItemStack stack, SeedPouchData data) {
        stack.set(SeedPouchPlatform.pouchDataType(), data);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            SeedPouchClientHooks.openScreen(hand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;

        ItemStack pouch = ctx.getItemInHand();
        SeedPouchData data = getData(pouch);
        String selId = data.selectedId();
        int count = selId.isEmpty() ? 0 : data.counts().getOrDefault(selId, 0);

        if (count > 0) {
            Item seedItem = SeedPouchData.resolveItem(selId);
            if (seedItem != Items.AIR) {
                ItemStack temp = new ItemStack(seedItem, 1);
                BlockHitResult hit = new BlockHitResult(ctx.getClickLocation(), ctx.getClickedFace(),
                        ctx.getClickedPos(), ctx.isInside());
                UseOnContext delegated = new UseOnContext(ctx.getLevel(), player, ctx.getHand(), temp, hit) {};
                InteractionResult res = temp.useOn(delegated);
                if (res.consumesAction()) {
                    if (!ctx.getLevel().isClientSide && !player.getAbilities().instabuild) {
                        setData(pouch, data.withRemoved(selId, 1));
                    }
                    return res;
                }
            }
        }

        if (ctx.getLevel().isClientSide) {
            SeedPouchClientHooks.openScreen(ctx.getHand());
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        SeedPouchData data = getData(stack);
        if (!data.selectedId().isEmpty()) {
            Item item = SeedPouchData.resolveItem(data.selectedId());
            int count = data.counts().getOrDefault(data.selectedId(), 0);
            if (item != Items.AIR && count > 0) {
                tooltip.add(Component.translatable("tooltip.seedpouch.active",
                        item.getDescription(), count));
            }
        }
        tooltip.add(Component.translatable("tooltip.seedpouch.stored",
                data.totalItems(), data.uniqueTypes()));
        tooltip.add(Component.translatable(data.autoPickup()
                ? "tooltip.seedpouch.autopickup_on" : "tooltip.seedpouch.autopickup_off"));
        tooltip.add(Component.translatable("tooltip.seedpouch.hint"));
    }
}
