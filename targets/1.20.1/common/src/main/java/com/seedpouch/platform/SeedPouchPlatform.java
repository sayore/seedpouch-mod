package com.seedpouch.platform;

import com.seedpouch.item.SeedPouchItem;

import java.util.function.Supplier;

public final class SeedPouchPlatform {
    public static final String MOD_ID = "seedpouch";

    public interface Bridge {
        void sendPouchAction(int action, String itemId, int amount, boolean offhand);
    }

    private static Supplier<SeedPouchItem> seedPouchSupplier;
    private static Bridge bridge;

    private SeedPouchPlatform() {}

    public static void init(Supplier<SeedPouchItem> seedPouch, Bridge platformBridge) {
        seedPouchSupplier = seedPouch;
        bridge = platformBridge;
    }

    public static SeedPouchItem seedPouch() {
        return seedPouchSupplier.get();
    }

    public static void sendPouchAction(int action, String itemId, int amount, boolean offhand) {
        if (bridge != null) {
            bridge.sendPouchAction(action, itemId, amount, offhand);
        }
    }
}
