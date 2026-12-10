package com.seedpouch.fabric;

import com.seedpouch.client.SeedPouchScreen;
import com.seedpouch.network.PouchActionPayload;
import com.seedpouch.platform.SeedPouchClientHooks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class SeedPouchFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SeedPouchClientHooks.setOpenScreenHandler(SeedPouchScreen::openForHand);
        SeedPouchFabric.setClientBridge((action, itemId, amount, offhand) ->
                ClientPlayNetworking.send(new PouchActionPayload(action, itemId, amount, offhand))
        );
    }
}
