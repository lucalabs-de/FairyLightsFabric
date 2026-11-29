package de.lucalabs.fairylights.renderer.block.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.lucalabs.fairylights.connection.PennantBuntingConnection;
import de.lucalabs.fairylights.feature.Pennant;
import de.lucalabs.fairylights.items.FairyLightItems;
import de.lucalabs.fairylights.renderer.ExtraModels;
import de.lucalabs.fairylights.renderer.FairyLightModelLayers;
import de.lucalabs.fairylights.renderer.RenderConstants;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import de.lucalabs.fairylights.util.Curve;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

public class PennantBuntingRenderer extends ConnectionRenderer<PennantBuntingConnection> {
    private final ImmutableMap<Item, ExtraModelKey<ExtraModels.Baked>> models = ImmutableMap.of(
            FairyLightItems.TRIANGLE_PENNANT, ExtraModels.TRIANGLE_PENNANT,
            FairyLightItems.SQUARE_PENNANT, ExtraModels.SQUARE_PENNANT
    );

    public PennantBuntingRenderer(final Function<ModelLayerLocation, ModelPart> baker) {
        super(baker, FairyLightModelLayers.PENNANT_WIRE, 0.25F);
    }

    @Override
    protected void render(
            final PennantBuntingConnection conn,
            final Curve catenary,
            final float delta,
            final PoseStack matrix,
            final MultiBufferSource source,
            final int packedLight,
            final int packedOverlay) {

        super.render(conn, catenary, delta, matrix, source, packedLight, packedOverlay);
        final Pennant[] currLights = conn.getFeatures();
        if (currLights != null) {
            // TODO I decided not to implement pennant text for now
//            final Font font = MinecraftClient.getInstance().font;
            final VertexConsumer buf = RenderConstants.atlasSolid(source);
            final int count = currLights.length;
            if (count == 0) {
                return;
            }
//            StyledString text = conn.getText();
//            if (text.length() > count) {
//                text = text.substring(0, count);
//            }
//            final int offset = (count - text.length()) / 2;
            for (int i = 0; i < count; i++) {
                final Pennant currPennant = currLights[i];
                final int color = currPennant.getColor();
                final float r = ((color >> 16) & 0xFF) / 255.0F;
                final float g = ((color >> 8) & 0xFF) / 255.0F;
                final float b = (color & 0xFF) / 255.0F;

                final ExtraModels.Baked model = ExtraModels.get(this.models.getOrDefault(currPennant.getItem(), ExtraModels.TRIANGLE_PENNANT));

                final Vec3 pos = currPennant.getPoint(delta);
                matrix.pushPose();
                matrix.translate(pos.x, pos.y, pos.z);
                matrix.mulPose(Axis.YP.rotation(-currPennant.getYaw(delta)));
                matrix.mulPose(Axis.ZP.rotation(currPennant.getPitch(delta)));
                matrix.mulPose(Axis.XP.rotation(currPennant.getRoll(delta)));
                matrix.pushPose();
                FastenerRenderer.renderBakedModel(model, matrix, buf, r, g, b, packedLight, packedOverlay);
                matrix.popPose();
//                if (i >= offset && i < offset + text.length()) {
//                    this.drawLetter(matrix, source, currPennant, packedLight, font, text, i - offset, 1, delta);
//                    this.drawLetter(matrix, source, currPennant, packedLight, font, text, text.length() - 1 - (i - offset), -1, delta);
//                }
                matrix.popPose();
            }
        }
    }

    public static float diffuseLight(float p_144949_, float p_144950_, float p_144951_) {
        return Math.min(p_144949_ * p_144949_ * 0.6F + p_144950_ * p_144950_ * ((3.0F + p_144950_) / 4.0F) + p_144951_ * p_144951_ * 0.8F, 1.0F);
    }


    public static LayerDefinition wireLayer() {
        return WireModel.createLayer(0, 17, 1);
    }
}
