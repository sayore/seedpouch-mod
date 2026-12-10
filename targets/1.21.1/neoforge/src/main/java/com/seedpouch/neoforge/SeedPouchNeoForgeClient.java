package com.seedpouch.neoforge;

import com.seedpouch.client.SeedPouchScreen;
import com.seedpouch.platform.SeedPouchClientHooks;
import com.seedpouch.platform.SeedPouchPlatform;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = SeedPouchPlatform.MOD_ID, dist = Dist.CLIENT)
public class SeedPouchNeoForgeClient {
    public SeedPouchNeoForgeClient(IEventBus modEventBus) {
        SeedPouchClientHooks.setOpenScreenHandler(SeedPouchScreen::openForHand);
        if (Boolean.getBoolean("seedpouch.visualTest")) {
            NeoForge.EVENT_BUS.register(new VisualTestRunner());
        }
    }
}
