package com.seedpouch;

import com.seedpouch.command.DemoCommand;
import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.network.PouchActionPayload;
import com.seedpouch.util.SeedFilter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(SeedPouchMod.MOD_ID)
public class SeedPouchMod {
    public static final String MOD_ID = "seedpouch";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);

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

    public SeedPouchMod(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(this::onItemPickup);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(MOD_ID);
        registrar.playToServer(
                PouchActionPayload.TYPE,
                PouchActionPayload.STREAM_CODEC,
                PouchActionPayload::handleServer
        );
    }

    private void registerCommands(RegisterCommandsEvent event) {
        DemoCommand.register(event.getDispatcher());
    }

    private void onItemPickup(ItemEntityPickupEvent.Pre event) {
        Player player = event.getPlayer();
        if (player.level().isClientSide) return;

        ItemStack ground = event.getItemEntity().getItem();
        if (!SeedFilter.isAllowed(ground)) return;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack inv = player.getInventory().getItem(i);
            if (inv.getItem() instanceof SeedPouchItem) {
                SeedPouchData data = SeedPouchItem.getData(inv);
                if (!data.autoPickup()) continue;
                var res = data.withAdded(ground.getItem(), ground.getCount());
                if (res.accepted() > 0) {
                    SeedPouchItem.setData(inv, res.data());
                    ground.shrink(res.accepted());
                    player.level().playSound(null, player.blockPosition(),
                            SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
                    if (ground.isEmpty()) {
                        event.getItemEntity().discard();
                        event.setCanPickup(TriState.FALSE);
                        return;
                    }
                }
            }
        }
    }
}
