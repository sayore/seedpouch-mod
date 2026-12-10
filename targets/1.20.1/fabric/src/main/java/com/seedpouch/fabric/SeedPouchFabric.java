package com.seedpouch.fabric;

import com.seedpouch.command.DemoCommand;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.network.PouchActionPayload;
import com.seedpouch.platform.SeedPouchPlatform;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class SeedPouchFabric implements ModInitializer {
    public static SeedPouchItem SEED_POUCH;

    private static SeedPouchPlatform.Bridge clientBridge;

    public static void setClientBridge(SeedPouchPlatform.Bridge bridge) {
        clientBridge = bridge;
    }

    @Override
    public void onInitialize() {
        SEED_POUCH = Registry.register(
                BuiltInRegistries.ITEM,
                new ResourceLocation(SeedPouchPlatform.MOD_ID, "seed_pouch"),
                new SeedPouchItem(new Item.Properties().stacksTo(1))
        );

        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                new ResourceLocation(SeedPouchPlatform.MOD_ID, "seedpouch_tab"),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.seedpouch"))
                        .icon(() -> SEED_POUCH.getDefaultInstance())
                        .displayItems((params, output) -> output.accept(SEED_POUCH))
                        .build()
        );

        SeedPouchPlatform.init(
                () -> SEED_POUCH,
                (action, itemId, amount, offhand) -> {
                    if (clientBridge != null) {
                        clientBridge.sendPouchAction(action, itemId, amount, offhand);
                    }
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(PouchActionPayload.ID, (server, player, handler, buf, responseSender) -> {
            PouchActionPayload payload = PouchActionPayload.decode(buf);
            server.execute(() -> PouchActionPayload.handleOnServer(payload, player));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) ->
                DemoCommand.register(dispatcher)
        );
    }
}
