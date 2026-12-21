package com.mochiv2.skill;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public final class MochiServerEvents {
    private MochiServerEvents() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                MochiAbility.tick(player);
            }
        });

        // Vào server: đánh dấu để gửi trạng thái đầu tiên cho client
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                MochiState.get(handler.getPlayer()).dirty = true);

        // Thoát: dọn RAM (cờ thức tỉnh đã nằm trong Attachment nên không mất)
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                MochiState.remove(handler.getPlayer().getUuid()));

        // Hủy sát thương nếu đang miễn sát thương hoặc né thành công (trả false = hủy)
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity instanceof ServerPlayerEntity player) || !MochiAbility.shouldBlockDamage(player, source));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity player) {
                MochiAbility.onDeath(player);
            }
        });
    }
}
