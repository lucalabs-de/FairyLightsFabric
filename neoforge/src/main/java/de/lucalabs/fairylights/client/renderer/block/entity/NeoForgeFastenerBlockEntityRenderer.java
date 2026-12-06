package de.lucalabs.fairylights.client.renderer.block.entity;

import de.lucalabs.fairylights.main.blocks.entity.FastenerBlockEntity;
import de.lucalabs.fairylights.main.fastener.RegularBlockView;
import de.lucalabs.fairylights.platform.Services;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/**
 * NeoForge frustum-culls block entities by {@link #getRenderBoundingBox}, whose default is the
 * single block. A fastener renders its connections (light strings) far beyond its own block, so the
 * common renderer's {@code shouldRenderOffScreen} alone is not enough on NeoForge — the string
 * disappears (and flickers while moving) whenever the fastener's block leaves the view frustum.
 *
 * This subclass of the common {@link FastenerBlockEntityRenderer} additionally reports a render box
 * that spans the whole connection, the same way the fence fastener entity does via its culling bounds.
 * The render box hook only exists on NeoForge, so it cannot live in the common renderer.
 */
public final class NeoForgeFastenerBlockEntityRenderer extends FastenerBlockEntityRenderer {

    public NeoForgeFastenerBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        super(context, new RegularBlockView());
    }

    @Override
    public AABB getRenderBoundingBox(final FastenerBlockEntity fastener) {
        return Services.COMPONENTS.maybeGet(fastener, Services.KEYS.FASTENER())
                .map(f -> f.getBounds().inflate(1.0D))
                .orElseGet(() -> new AABB(fastener.getBlockPos()));
    }
}
