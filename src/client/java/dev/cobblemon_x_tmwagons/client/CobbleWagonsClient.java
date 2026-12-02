package dev.cobblemon_x_tmwagons.client;

import dev.cobblemon_x_tmwagons.CobbleWagons;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class CobbleWagonsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(CobbleWagons.HARNESS, HarnessRenderer::new);
    }
}
