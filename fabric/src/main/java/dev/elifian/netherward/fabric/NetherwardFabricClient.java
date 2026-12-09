package dev.elifian.netherward.fabric;

import dev.elifian.netherward.common.client.compass.CompassNeedle;
import dev.elifian.netherward.common.client.damnation.Gloom;
import dev.elifian.netherward.common.client.damnation.RiftRenderer;
import dev.elifian.netherward.common.client.damnation.Rifts;
import dev.elifian.netherward.common.client.render.CoreShader;
import dev.elifian.netherward.common.client.transition.HellVision;
import dev.elifian.netherward.common.config.NetherwardClientConfig;
import dev.elifian.netherward.common.init.NetherwardItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

public final class NetherwardFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NetherwardClientConfig.init();
        ItemProperties.register(NetherwardItems.INFERNAL_COMPASS.get(), ResourceLocation.withDefaultNamespace("angle"), CompassNeedle::angle);
        ClientTickEvents.END_CLIENT_TICK.register(NetherwardFabricClient::tick);
        ClientPlayConnectionEvents.DISCONNECT.register(NetherwardFabricClient::disconnect);
        CoreShaderRegistrationCallback.EVENT.register(NetherwardFabricClient::registerShaders);
        WorldRenderEvents.BEFORE_ENTITIES.register(NetherwardFabricClient::renderRifts);
    }

    private static void tick(Minecraft client) {
        HellVision.tick();
        Rifts.tick();
        Gloom.tick();
    }

    private static void disconnect(ClientPacketListener handler, Minecraft client) {
        HellVision.forget();
        Rifts.forget();
        Gloom.forget();
    }

    private static void renderRifts(WorldRenderContext context) {
        RiftRenderer.render(context.positionMatrix(), context.projectionMatrix(), context.camera(), context.tickCounter().getGameTimeDeltaPartialTick(false));
    }

    private static void registerShaders(CoreShaderRegistrationCallback.RegistrationContext context) {
        for (CoreShader shader : CoreShader.values()) {
            try {
                context.register(shader.id(), shader.format(), shader::load);
            } catch (Exception exception) {
                shader.fail(exception);
            }
        }
    }
}
