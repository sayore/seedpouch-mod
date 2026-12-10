package com.seedpouch.neoforge;

import com.seedpouch.command.DemoCommand;
import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.network.PouchActionPayload;
import com.seedpouch.platform.SeedPouchPlatform;
import com.seedpouch.util.SeedPouchAutoPickup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(SeedPouchPlatform.MOD_ID)
public class SeedPouchNeoForge {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SeedPouchPlatform.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SeedPouchPlatform.MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SeedPouchPlatform.MOD_ID);

    public static final DeferredItem<SeedPouchItem> SEED_POUCH = ITEMS.register(
            "seed_pouch",
            () -> new SeedPouchItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SeedPouchData>> POUCH_DATA =
            DATA_COMPONENTS.register("pouch_data", () ->
                    DataComponentType.<SeedPouchData>builder()
                            .persistent(SeedPouchData.CODEC)
                            .networkSynchronized(SeedPouchData.STREAM_CODEC)
                            .build()
            );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SEEDPOUCH_TAB =
            CREATIVE_TABS.register("seedpouch_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.seedpouch"))
                    .icon(() -> SEED_POUCH.get().getDefaultInstance())
                    .displayItems((params, output) -> output.accept(SEED_POUCH.get()))
                    .build()
            );

    public SeedPouchNeoForge(IEventBus modEventBus) {
        SeedPouchPlatform.init(
                SEED_POUCH::get,
                POUCH_DATA::get,
                (action, itemId, amount, offhand) ->
                        PacketDistributor.sendToServer(new PouchActionPayload(action, itemId, amount, offhand))
        );

        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(this::onItemPickup);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                PouchActionPayload.TYPE,
                PouchActionPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        PouchActionPayload.handleOnServer(payload, sp);
                    }
                })
        );
    }

    private void registerCommands(RegisterCommandsEvent event) {
        DemoCommand.register(event.getDispatcher());
    }

    private void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (SeedPouchAutoPickup.tryAbsorb(event.getPlayer(), event.getItemEntity())) {
            event.setCanPickup(TriState.FALSE);
        }
    }
}
