package dev.elifian.netherward.neoforge;

import dev.elifian.netherward.common.client.compass.CompassNeedle;
import dev.elifian.netherward.common.client.damnation.Gloom;
import dev.elifian.netherward.common.client.damnation.RiftRenderer;
import dev.elifian.netherward.common.client.damnation.Rifts;
import dev.elifian.netherward.common.client.render.CoreShader;
import dev.elifian.netherward.common.client.transition.HellVision;
import dev.elifian.netherward.common.config.NetherwardClientConfig;
import dev.elifian.netherward.common.init.NetherwardItems;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class NetherwardNeoForgeClient {
    private NetherwardNeoForgeClient() {
    }

    public static void init(IEventBus modEventBus) {
        NetherwardClientConfig.init();
        modEventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(NetherwardNeoForgeClient::registerItemProperty));
        modEventBus.addListener(RegisterShadersEvent.class, NetherwardNeoForgeClient::registerShaders);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, NetherwardNeoForgeClient::tick);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, NetherwardNeoForgeClient::logOut);
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, NetherwardNeoForgeClient::renderRifts);
    }

    private static void tick(ClientTickEvent.Post event) {
        HellVision.tick();
        Rifts.tick();
        Gloom.tick();
    }

    private static void logOut(ClientPlayerNetworkEvent.LoggingOut event) {
        HellVision.forget();
        Rifts.forget();
        Gloom.forget();
    }

    private static void renderRifts(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) RiftRenderer.render(event.getModelViewMatrix(), event.getProjectionMatrix(), event.getCamera(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }

    private static void registerItemProperty() {
        ItemProperties.register(NetherwardItems.INFERNAL_COMPASS.get(), ResourceLocation.withDefaultNamespace("angle"), CompassNeedle::angle);
    }

    private static void registerShaders(RegisterShadersEvent event) {
        for (CoreShader shader : CoreShader.values()) {
            try {
                event.registerShader(new ShaderInstance(event.getResourceProvider(), shader.id(), shader.format()), shader::load);
            } catch (Exception exception) {
                shader.fail(exception);
            }
        }
    }
}
