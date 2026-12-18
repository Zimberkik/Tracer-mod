package com.example.tracermod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Items;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Environment(EnvType.CLIENT)
public class TracerMod implements ClientModInitializer {

    public static final String MOD_ID = "tracermod";

    private static final Set<UUID> MARKED_PLAYERS = Collections.synchronizedSet(new HashSet<>());

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) return;

            for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                if (player == client.player) continue;
                if (player.getMainHandStack().getItem() == Items.IRON_SWORD) {
                    MARKED_PLAYERS.add(player.getUuid());
                }
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            MARKED_PLAYERS.clear();
        });

        TracerRenderer.register();
    }

    public static boolean isMarked(UUID uuid) {
        return MARKED_PLAYERS.contains(uuid);
    }
}