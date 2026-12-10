package com.seedpouch.fabric;

import com.seedpouch.command.DemoCommand;
import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.network.PouchActionPayload;
import com.seedpouch.platform.SeedPouchPlatform;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class SeedPouchFabric implements ModInitializer {
    public static SeedPouchItem SEED_POUCH;
    public static DataComponentType<SeedPouchData> POUCH_DATA;

    private static SeedPouchPlatform.Bridge clientBridge;

    public static void setClientBridge(SeedPouchPlatform.Bridge bridge) {
        clientBridge = bridge;
    }

    @Override
    public void onInitialize() {
        SEED_POUCH = Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(SeedPouchPlatform.MOD_ID, "seed_pouch"),
                new SeedPouchItem(new Item.Properties().stacksTo(1))
        );

        POUCH_DATA = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                ResourceLocation.fromNamespaceAndPath(SeedPouchPlatform.MOD_ID, "pouch_data"),
                DataComponentType.<SeedPouchData>builder()
                        .persistent(SeedPouchData.CODEC)
                        .networkSynchronized(SeedPouchData.STREAM_CODEC)
                        .build()
        );

        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(SeedPouchPlatform.MOD_ID, "seedpouch_tab"),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.seedpouch"))
                        .icon(() -> SEED_POUCH.getDefaultInstance())
                        .displayItems((params, output) -> output.accept(SEED_POUCH))
                        .build()
        );

        SeedPouchPlatform.init(
                () -> SEED_POUCH,
                () -> POUCH_DATA,
                (action, itemId, amount, offhand) -> {
                    if (clientBridge != null) {
                        clientBridge.sendPouchAction(action, itemId, amount, offhand);
                    }
                }
        );

        PayloadTypeRegistry.playC2S().register(PouchActionPayload.TYPE, PouchActionPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PouchActionPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> PouchActionPayload.handleOnServer(payload, ctx.player()))
        );

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) ->
                DemoCommand.register(dispatcher)
        );
    }
}
