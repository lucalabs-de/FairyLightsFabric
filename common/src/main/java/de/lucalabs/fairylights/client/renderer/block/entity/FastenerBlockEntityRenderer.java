package de.lucalabs.fairylights.client.renderer.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import de.lucalabs.fairylights.main.blocks.entity.FastenerBlockEntity;
import de.lucalabs.fairylights.platform.Services;
import de.lucalabs.fairylights.main.fastener.BlockView;
import de.lucalabs.fairylights.main.fastener.Fastener;
import de.lucalabs.fairylights.client.renderer.RenderConstants;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

public class FastenerBlockEntityRenderer implements BlockEntityRenderer<FastenerBlockEntity, FastenerBlockEntityRenderer.State> {

    private final BlockView view;
    private final FastenerRenderer renderer;

    public FastenerBlockEntityRenderer(final BlockEntityRendererProvider.Context context, final BlockView view) {
        this.view = view;
        this.renderer = new FastenerRenderer(context::bakeLayer);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            final FastenerBlockEntity fastener,
            final State state,
            final float delta,
            final Vec3 cameraPos,
            final ModelFeatureRenderer.CrumblingOverlay crumbling) {

        BlockEntityRenderer.super.extractRenderState(fastener, state, delta, cameraPos, crumbling);
        state.fastener = Services.COMPONENTS.maybeGet(fastener, Services.KEYS.FASTENER()).orElse(null);
        state.offset = fastener.getOffset();
        state.delta = delta;
    }

    @Override
    public void submit(final State state, final PoseStack matrix, final SubmitNodeCollector collector, final CameraRenderState camera) {
        if (state.fastener == null) {
            return;
        }
        matrix.pushPose();
        matrix.translate(state.offset.x, state.offset.y, state.offset.z);
        RenderConstants.submit(collector, matrix, (local, source) ->
                this.renderer.render(state.fastener, state.delta, local, source, state.lightCoords, OverlayTexture.NO_OVERLAY));
        this.renderer.submitTexts(state.fastener, state.delta, matrix, collector, state.lightCoords);
        matrix.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        Fastener<?> fastener;
        Vec3 offset = Vec3.ZERO;
        float delta;
    }
}
