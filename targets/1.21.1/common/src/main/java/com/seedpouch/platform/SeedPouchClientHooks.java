package com.seedpouch.platform;

import net.minecraft.world.InteractionHand;

import java.util.function.Consumer;

public final class SeedPouchClientHooks {
    private static Consumer<InteractionHand> openScreenHandler = hand -> {};

    private SeedPouchClientHooks() {}

    public static void setOpenScreenHandler(Consumer<InteractionHand> handler) {
        openScreenHandler = handler != null ? handler : hand -> {};
    }

    public static void openScreen(InteractionHand hand) {
        openScreenHandler.accept(hand);
    }
}
