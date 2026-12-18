package com.example.tracermod;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class TracerRenderer {

    public static void register() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) return;

            MatrixStack matrices = context.matrixStack();
            if (matrices == null) return;

            VertexConsumerProvider consumers = context.consumers();
            if (consumers == null) return;

            Vec3d cameraPos = context.camera().getPos();
            VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());

            for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                if (player == client.player) continue;
                if (!TracerMod.isMarked(player.getUuid())) continue;

                Vec3d start = client.player.getEyePos().subtract(cameraPos);
                Vec3d end = player.getPos().add(0, player.getHeight() / 2.0, 0).subtract(cameraPos);

                drawLine(matrices, buffer, start, end, 1.0f, 0.0f, 0.0f, 1.0f);
            }
        });
    }

    private static void drawLine(MatrixStack matrices, VertexConsumer buffer,
                                  Vec3d start, Vec3d end,
                                  float red, float green, float blue, float alpha) {
        MatrixStack.Entry entry = matrices.peek();

        buffer.vertex(entry, (float) start.x, (float) start.y, (float) start.z)
              .color(red, green, blue, alpha)
              .normal(entry, 0, 1, 0);

        buffer.vertex(entry, (float) end.x, (float) end.y, (float) end.z)
              .color(red, green, blue, alpha)
              .normal(entry, 0, 1, 0);
    }
}