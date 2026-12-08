package de.lucalabs.fairylights.client.renderer.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.lucalabs.fairylights.main.connection.GarlandTinselConnection;
import de.lucalabs.fairylights.client.renderer.FairyLightModelLayers;
import de.lucalabs.fairylights.client.renderer.RenderConstants;
import de.lucalabs.fairylights.main.util.Catenary;
import de.lucalabs.fairylights.main.util.RandomArray;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import de.lucalabs.fairylights.client.renderer.RenderConstants.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import java.util.function.Function;

public class GarlandTinselRenderer extends ConnectionRenderer<GarlandTinselConnection> {

    private static final RandomArray RAND = new RandomArray(9171, 128);

    private final StripModel strip;

    public GarlandTinselRenderer(final Function<ModelLayerLocation, ModelPart> baker) {
        super(baker, FairyLightModelLayers.TINSEL_WIRE);
        this.strip = new StripModel(baker.apply(FairyLightModelLayers.TINSEL_STRIP));
    }

    @Override
    protected int getWireColor(final GarlandTinselConnection conn) {
        return conn.getColor();
    }

    @Override
    protected void renderSegment(
            final GarlandTinselConnection connection,
            final Catenary.SegmentView it,
            final float delta,
            final PoseStack matrix,
            final int packedLight,
            final BufferSource source,
            final int packedOverlay) {
        super.renderSegment(connection, it, delta, matrix, packedLight, source, packedOverlay);
        final int color = connection.getColor();
        final float r = ((color >> 16) & 0xFF) / 255.0F;
        final float g = ((color >> 8) & 0xFF) / 255.0F;
        final float b = (color & 0xFF) / 255.0F;
        matrix.pushPose();
        matrix.translate(it.getX(0.0F), it.getY(0.0F), it.getZ(0.0F));
        matrix.rotate(Axis.YP.rotation(-it.getYaw()));
        matrix.rotate(Axis.ZP.rotation(it.getPitch()));
        final float length = it.getLength();
        final int rings = Mth.ceil(length * 64);
        final int hash = connection.getUUID().hashCode();
        final int index = it.getIndex();
        final VertexConsumer buf = RenderConstants.solid(source);
        for (int i = 0; i < rings; i++) {
            final double t = i / (float) rings * length;
            matrix.pushPose();
            matrix.translate(t, 0.0F, 0.0F);
            final float rotX = RAND.get(31 * (index + 31 * i) + hash) * 22;
            final float rotY = RAND.get(31 * (index + 3 + 31 * i) + hash) * 180;
            final float rotZ = RAND.get(31 * (index + 7 + 31 * i) + hash) * 180;
            matrix.rotate(Axis.XP.rotationDegrees(rotZ));
            matrix.rotate(Axis.YP.rotationDegrees(rotY));
            matrix.rotate(Axis.ZP.rotationDegrees(rotX));
            matrix.scale(1.0F, RAND.get(i * 63) * 0.1F + 1.0F, 0.5F);
            this.strip.renderToBuffer(matrix, buf, packedLight, packedOverlay, r, g, b, 1.0F);
            matrix.popPose();
        }

        matrix.popPose();
    }

    public static LayerDefinition wireLayer() {
        return WireModel.createLayer(62, 0, 1);
    }

    public static class StripModel extends Model<Void> {
        final ModelPart root;

        StripModel(final ModelPart root) {
            super(root, RenderTypes::entityCutout);
            this.root = root;
        }

        public static LayerDefinition createLayer() {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create()
                    .texOffs(62, 0)
                    .addBox(-0.5F, -3.0F, 0.0F, 1.0F, 6.0F, 0.0F), PartPose.ZERO);
            return LayerDefinition.create(mesh, 128, 128);
        }

        public void renderToBuffer(final PoseStack matrix, final VertexConsumer builder, final int light, final int overlay, final float r, final float g, final float b, final float a) {
            this.root.render(matrix, builder, light, overlay, ARGB.colorFromFloat(a, r, g, b));
        }
    }
}
