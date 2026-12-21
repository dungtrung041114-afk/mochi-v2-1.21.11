package com.mochiv2.client;

import com.mochiv2.client.render.MochiFxRenderer;
import com.mochiv2.entity.MochiEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/** Điểm vào phía client: phím, mạng, HUD, M1, renderer mesh 3D. (Giai đoạn 3+ sẽ thêm mixin.) */
public class MochiClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MochiKeys.register();
        ClientNetworking.register();
        MochiHud.register();
        MochiM1.register();
        EntityRendererRegistry.register(MochiEntities.FX, MochiFxRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientMochiState.tick();
            MochiKeys.tick(client);
        });
    }
}
