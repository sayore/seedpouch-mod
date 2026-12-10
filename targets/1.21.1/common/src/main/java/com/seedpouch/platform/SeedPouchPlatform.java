package com.seedpouch.platform;

import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import net.minecraft.core.component.DataComponentType;

import java.util.function.Supplier;

public final class SeedPouchPlatform {
    public static final String MOD_ID = "seedpouch";

    public interface Bridge {
        void sendPouchAction(int action, String itemId, int amount, boolean offhand);
    }

    private static Supplier<SeedPouchItem> seedPouchSupplier;
    private static Supplier<DataComponentType<SeedPouchData>> pouchDataSupplier;
    private static Bridge bridge;

    private SeedPouchPlatform() {}

    public static void init(
            Supplier<SeedPouchItem> seedPouch,
            Supplier<DataComponentType<SeedPouchData>> pouchData,
            Bridge platformBridge
    ) {
        seedPouchSupplier = seedPouch;
        pouchDataSupplier = pouchData;
        bridge = platformBridge;
    }

    public static SeedPouchItem seedPouch() {
        return seedPouchSupplier.get();
    }

    public static DataComponentType<SeedPouchData> pouchDataType() {
        return pouchDataSupplier.get();
    }

    public static void sendPouchAction(int action, String itemId, int amount, boolean offhand) {
        if (bridge != null) {
            bridge.sendPouchAction(action, itemId, amount, offhand);
        }
    }
}
