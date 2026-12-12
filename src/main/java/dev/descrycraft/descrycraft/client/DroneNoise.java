package dev.descrycraft.descrycraft.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** One GUI quad, with immutable per-frame noise parameters carried in its vertex color. */
public final class DroneNoise {
    public static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("descrycraft", "pipeline/screen_noise"))
            .withVertexShader(Identifier.fromNamespaceAndPath("descrycraft", "core/screen_noise"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("descrycraft", "core/screen_noise"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .build();

    private DroneNoise() {}

    public static void render(GuiGraphicsExtractor graphics, int guiWidth, int guiHeight,
                              double density, long seed, boolean detonation) {
        if (density <= 0.0D || guiWidth <= 0 || guiHeight <= 0) {
            return;
        }
        // R holds density, GB hold the seed, A selects the distribution. The shader decodes all
        // four channels before computing its own alpha, so later GUI extraction cannot change it.
        int packed = ((detonation ? 255 : 128) << 24)
                | ((int) Math.ceil(Mth.clamp(density, 0.0D, 1.0D) * 255.0D) << 16)
                | ((int) seed & 0xFFFF);
        graphics.fill(PIPELINE, 0, 0, guiWidth, guiHeight, packed);
    }
}
