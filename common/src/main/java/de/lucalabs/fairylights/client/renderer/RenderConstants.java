package de.lucalabs.fairylights.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import de.lucalabs.fairylights.Constants;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;

public class RenderConstants {

    @FunctionalInterface
    public interface BufferSource {
        VertexConsumer getBuffer(RenderType type);
    }

    public static final float HIGHLIGHT_ALPHA = 0.4F;
    public static final int HIGHLIGHT_COLOR = ARGB.colorFromFloat(HIGHLIGHT_ALPHA, 0.0F, 0.0F, 0.0F);
    public static final float HIGHLIGHT_LINE_WIDTH = 2.0F;

    public static final SpriteId TEXTURE = new SpriteId(
            TextureAtlas.LOCATION_BLOCKS,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "entity/connections"));

    public static final RenderType SOLID = RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS);

    private static final RenderPipeline GLOW_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pipeline/glow"))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            // MC 26.3 uses reverse-Z depth, so polygon bias flips sign compared to 26.1
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0F, 1.0F))
            .build();

    public static final RenderType TRANSLUCENT = glowType("fairylights_glow", GLOW_PIPELINE);

    private static final List<RenderType> LAYERS = List.of(SOLID, TRANSLUCENT);

    private static RenderType glowType(final String name, final RenderPipeline pipeline) {
        return RenderType.create(name, RenderSetup.builder(pipeline)
                .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
                .useLightmap()
                .useOverlay()
                .createRenderSetup());
    }

    public static VertexConsumer solid(final BufferSource source) {
        return buffer(source, SOLID);
    }

    public static VertexConsumer atlasSolid(final BufferSource source) {
        return source.getBuffer(SOLID);
    }

    public static VertexConsumer translucent(final BufferSource source) {
        return buffer(source, TRANSLUCENT);
    }

    private static VertexConsumer buffer(final BufferSource source, final RenderType type) {
        return Minecraft.getInstance().getAtlasManager().get(TEXTURE).wrap(source.getBuffer(type));
    }

    public static void submit(final SubmitNodeCollector collector, final PoseStack matrix, final BiConsumer<PoseStack, BufferSource> draw) {
        for (final RenderType layer : LAYERS) {
            collector.submitCustomGeometry(matrix, layer, (pose, consumer) -> {
                final PoseStack local = new PoseStack();
                local.last().set(pose);
                draw.accept(local, type -> type == layer ? consumer : DiscardingVertexConsumer.INSTANCE);
            });
        }
    }
}
