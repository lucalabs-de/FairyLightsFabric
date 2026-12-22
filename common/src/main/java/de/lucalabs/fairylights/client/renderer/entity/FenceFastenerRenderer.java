package de.lucalabs.fairylights.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import de.lucalabs.fairylights.platform.Services;
import de.lucalabs.fairylights.main.entity.FenceFastenerEntity;
import de.lucalabs.fairylights.main.fastener.Fastener;
import de.lucalabs.fairylights.client.renderer.ExtraModels;
import de.lucalabs.fairylights.client.renderer.RenderConstants;
import de.lucalabs.fairylights.client.renderer.block.entity.FastenerRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;

public final class FenceFastenerRenderer extends EntityRenderer<FenceFastenerEntity, FenceFastenerRenderer.State> {
    private final FastenerRenderer renderer;

    public FenceFastenerRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.renderer = new FastenerRenderer(context::bakeLayer);
    }

    @Override
    protected int getBlockLightLevel(final FenceFastenerEntity entity, final BlockPos pos) {
        return entity.level().getBrightness(LightLayer.BLOCK, entity.blockPosition());
    }

    @Override
    public boolean shouldRender(final FenceFastenerEntity entity, final Frustum frustum, final double x, final double y, final double z, final float partialTicks) {
        return entity.getCullingBounds().map(frustum::isVisible).orElseGet(() -> super.shouldRender(entity, frustum, x, y, z, partialTicks));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(final FenceFastenerEntity entity, final State state, final float delta) {
        super.extractRenderState(entity, state, delta);
        state.fastener = Services.COMPONENTS.maybeGet(entity, Services.KEYS.FASTENER()).orElse(null);
        state.delta = delta;
    }

    @Override
    public void submit(final State state, final PoseStack matrix, final SubmitNodeCollector collector, final CameraRenderState camera) {
        final ExtraModels.Baked model = ExtraModels.get(ExtraModels.FENCE_FASTENER);
        RenderConstants.submit(collector, matrix, (local, source) -> {
            local.pushPose();
            FastenerRenderer.renderBakedModel(model, local, RenderConstants.atlasSolid(source), 1.0F, 1.0F, 1.0F, state.lightCoords, OverlayTexture.NO_OVERLAY);
            local.popPose();
            if (state.fastener != null) {
                this.renderer.render(state.fastener, state.delta, local, source, state.lightCoords, OverlayTexture.NO_OVERLAY);
            }
        });
        if (state.fastener != null) {
            this.renderer.submitTexts(state.fastener, state.delta, matrix, collector, state.lightCoords);
        }
        super.submit(state, matrix, collector, camera);
    }

    public static final class State extends EntityRenderState {
        Fastener<?> fastener;
        float delta;
    }
}
