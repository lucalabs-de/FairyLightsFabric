package de.lucalabs.fairylights.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.lucalabs.fairylights.FairyLights;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;

public class RenderConstants {

    public static final float HIGHLIGHT_ALPHA = 0.4F;
    public static final int HIGHLIGHT_COLOR = ARGB.colorFromFloat(HIGHLIGHT_ALPHA, 0.0F, 0.0F, 0.0F);
    public static final float HIGHLIGHT_LINE_WIDTH = 2.0F;

    public static final SpriteId TEXTURE = new SpriteId(
            TextureAtlas.LOCATION_BLOCKS,
            Identifier.fromNamespaceAndPath(FairyLights.ID, "entity/connections"));

    public static final RenderType SOLID = RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS);

    public static final RenderType TRANSLUCENT = RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);

    private static final List<RenderType> LAYERS = List.of(SOLID, TRANSLUCENT);

    public static VertexConsumer solid(final MultiBufferSource source) {
        return buffer(source, SOLID);
    }

    public static VertexConsumer translucent(final MultiBufferSource source) {
        return buffer(source, TRANSLUCENT);
    }

    private static VertexConsumer buffer(final MultiBufferSource source, final RenderType type) {
        return TEXTURE.buffer(Minecraft.getInstance().getAtlasManager(), source, id -> type);
    }

    public static void submit(final SubmitNodeCollector collector, final PoseStack matrix, final BiConsumer<PoseStack, MultiBufferSource> draw) {
        for (final RenderType layer : LAYERS) {
            collector.submitCustomGeometry(matrix, layer, (pose, consumer) -> {
                final PoseStack local = new PoseStack();
                local.last().set(pose);
                draw.accept(local, type -> type == layer ? consumer : DiscardingVertexConsumer.INSTANCE);
            });
        }
    }
}
