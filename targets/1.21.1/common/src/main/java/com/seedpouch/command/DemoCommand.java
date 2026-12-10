package com.seedpouch.command;

import com.mojang.brigadier.CommandDispatcher;
import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.platform.SeedPouchPlatform;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class DemoCommand {
    private DemoCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("seedpouch")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("demo")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ItemStack pouch = SeedPouchPlatform.seedPouch().getDefaultInstance();
                            SeedPouchData data = SeedPouchData.EMPTY;

                            Object[][] demoItems = {
                                    {Items.WHEAT_SEEDS, 2450},
                                    {Items.BEETROOT_SEEDS, 840},
                                    {Items.MELON_SEEDS, 512},
                                    {Items.PUMPKIN_SEEDS, 384},
                                    {Items.TORCHFLOWER_SEEDS, 192},
                                    {Items.PITCHER_POD, 128},
                                    {Items.OAK_SAPLING, 1280},
                                    {Items.SPRUCE_SAPLING, 960},
                                    {Items.BIRCH_SAPLING, 720},
                                    {Items.JUNGLE_SAPLING, 320},
                                    {Items.ACACIA_SAPLING, 410},
                                    {Items.DARK_OAK_SAPLING, 540},
                                    {Items.CHERRY_SAPLING, 640},
                                    {Items.MANGROVE_PROPAGULE, 256},
                                    {Items.NETHER_WART, 512},
                                    {Items.COCOA_BEANS, 300},
                                    {Items.SUGAR_CANE, 1600},
                                    {Items.BAMBOO, 4200}
                            };

                            for (Object[] row : demoItems) {
                                data = data.withAdded((Item) row[0], (int) row[1]).data();
                            }
                            SeedPouchItem.setData(pouch, data);
                            player.setItemInHand(InteractionHand.MAIN_HAND, pouch);
                            ctx.getSource().sendSuccess(() -> Component.literal("SeedPouch demo bag equipped!"), true);
                            return 1;
                        })));
    }
}
