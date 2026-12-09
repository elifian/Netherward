package dev.elifian.netherward.common.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import dev.elifian.netherward.common.Netherward;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/** Loaders compile these through their shader registration hooks on every resource reload, which also own closing them. */
public enum CoreShader {
    INFERNAL_COMPASS("infernal_compass", DefaultVertexFormat.POSITION_TEX),
    HELL_VISION("hell_vision", DefaultVertexFormat.POSITION_TEX),
    HELL_RIFT("hell_rift", DefaultVertexFormat.POSITION_TEX),
    HELL_SPREAD("hell_spread", DefaultVertexFormat.POSITION_TEX),
    HELL_RELIEF("hell_relief", DefaultVertexFormat.BLOCK);

    private static final Logger LOGGER = LogUtils.getLogger();

    private final ResourceLocation id;
    private final VertexFormat format;
    private ShaderInstance instance;

    CoreShader(String path, VertexFormat format) {
        this.id = Netherward.id(path);
        this.format = format;
    }

    public ResourceLocation id() {
        return this.id;
    }

    public VertexFormat format() {
        return this.format;
    }

    public ShaderInstance get() {
        return this.instance;
    }

    public void load(ShaderInstance instance) {
        this.instance = instance;
    }

    public void fail(Throwable error) {
        LOGGER.error("Disabling shader {} until the next resource reload", this.id, error);
        this.instance = null;
    }
}
