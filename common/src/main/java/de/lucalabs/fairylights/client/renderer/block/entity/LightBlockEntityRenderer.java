package de.lucalabs.fairylights.client.renderer.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.lucalabs.fairylights.main.blocks.LightBlock;
import de.lucalabs.fairylights.main.blocks.entity.LightBlockEntity;
import de.lucalabs.fairylights.main.feature.light.Light;
import de.lucalabs.fairylights.main.feature.light.LightBehavior;
import de.lucalabs.fairylights.client.model.light.LightModel;
import de.lucalabs.fairylights.client.renderer.RenderConstants;
import de.lucalabs.fairylights.client.renderer.RenderConstants.BufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;

public class LightBlockEntityRenderer implements BlockEntityRenderer<LightBlockEntity, LightBlockEntityRenderer.State> {
    private final LightRenderer lights;

    public LightBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        this.lights = new LightRenderer(context::bakeLayer);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            final LightBlockEntity entity,
            final State state,
            final float delta,
            final Vec3 cameraPos,
            final ModelFeatureRenderer.CrumblingOverlay crumbling) {

        BlockEntityRenderer.super.extractRenderState(entity, state, delta, cameraPos, crumbling);
        state.light = entity.getLight();
        state.blockState = entity.getBlockState();
        state.delta = delta;
    }

    @Override
    public void submit(final State state, final PoseStack matrix, final SubmitNodeCollector collector, final CameraRenderState camera) {
        RenderConstants.submit(collector, matrix, (local, source) -> this.render(state, local, source, state.light));
    }

    private <T extends LightBehavior> void render(
            final State entity,
            final PoseStack matrix,
            final BufferSource source,
            final Light<T> light) {

        final LightModel<T> model = this.lights.getModel(light, -1);
        final AABB box = model.getBounds();
        final BlockState state = entity.blockState;
        final AttachFace face = state.getValue(LightBlock.FACE);
        final float rotation = state.getValue(LightBlock.FACING).toYRot();
        matrix.pushPose();
        matrix.translate(0.5D, 0.5D, 0.5D);
        matrix.rotate(Axis.YP.rotationDegrees(180.0F - rotation));
        if (light.getVariant().isOrientable()) {
            if (face == AttachFace.WALL) {
                matrix.rotate(Axis.XP.rotationDegrees(90.0F));
            } else if (face == AttachFace.FLOOR) {
                matrix.rotate(Axis.XP.rotationDegrees(-180.0F));
            }
            matrix.translate(0.0D, 0.5D, 0.0D);
        } else {
            if (face == AttachFace.CEILING) {
                matrix.translate(0.0D, 0.25D, 0.0D);
            } else if (face == AttachFace.WALL) {
                matrix.translate(0.0D, 3.0D / 16.0D, 0.125D);
            } else {
                matrix.translate(0.0D, -box.minY - model.getFloorOffset() - 0.5D, 0.0D);
            }
        }
        this.lights.render(matrix, this.lights.start(source), light, model, entity.delta, entity.lightCoords, OverlayTexture.NO_OVERLAY);
        matrix.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        Light<?> light;
        BlockState blockState;
        float delta;
    }
}
