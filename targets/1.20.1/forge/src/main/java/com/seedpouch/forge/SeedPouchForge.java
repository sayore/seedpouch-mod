package com.seedpouch.forge;

import com.seedpouch.client.SeedPouchScreen;
import com.seedpouch.command.DemoCommand;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.network.PouchActionPayload;
import com.seedpouch.platform.SeedPouchClientHooks;
import com.seedpouch.platform.SeedPouchPlatform;
import com.seedpouch.util.SeedPouchAutoPickup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;

@Mod(SeedPouchPlatform.MOD_ID)
public class SeedPouchForge {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SeedPouchPlatform.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SeedPouchPlatform.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SeedPouchPlatform.MOD_ID);

    public static final RegistryObject<SeedPouchItem> SEED_POUCH = ITEMS.register(
            "seed_pouch",
            () -> new SeedPouchItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<CreativeModeTab> SEEDPOUCH_TAB = CREATIVE_TABS.register(
            "seedpouch_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.seedpouch"))
                    .icon(() -> SEED_POUCH.get().getDefaultInstance())
                    .displayItems((params, output) -> output.accept(SEED_POUCH.get()))
                    .build()
    );

    public SeedPouchForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        CREATIVE_TABS.register(modBus);

        CHANNEL.registerMessage(
                0,
                PouchActionPayload.class,
                PouchActionPayload::encode,
                PouchActionPayload::decode,
                (msg, ctxSup) -> {
                    var ctx = ctxSup.get();
                    ctx.enqueueWork(() -> {
                        ServerPlayer sender = ctx.getSender();
                        if (sender != null) {
                            PouchActionPayload.handleOnServer(msg, sender);
                        }
                    });
                    ctx.setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        SeedPouchPlatform.init(
                SEED_POUCH::get,
                (action, itemId, amount, offhand) ->
                        CHANNEL.sendToServer(new PouchActionPayload(action, itemId, amount, offhand))
        );

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                SeedPouchClientHooks.setOpenScreenHandler(SeedPouchScreen::openForHand)
        );

        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
        MinecraftForge.EVENT_BUS.addListener(this::onItemPickup);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        DemoCommand.register(event.getDispatcher());
    }

    private void onItemPickup(EntityItemPickupEvent event) {
        if (SeedPouchAutoPickup.tryAbsorb(event.getEntity(), event.getItem())) {
            event.setCanceled(true);
        }
    }
}
