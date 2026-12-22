package de.lucalabs.fairylights.client.renderer.block.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.lucalabs.fairylights.main.connection.PennantBuntingConnection;
import de.lucalabs.fairylights.main.feature.Pennant;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.client.renderer.ExtraModels;
import de.lucalabs.fairylights.client.renderer.FairyLightModelLayers;
import de.lucalabs.fairylights.client.renderer.RenderConstants;
import de.lucalabs.fairylights.main.util.Curve;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import de.lucalabs.fairylights.client.renderer.RenderConstants.BufferSource;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class PennantBuntingRenderer extends ConnectionRenderer<PennantBuntingConnection> {
    private final ImmutableMap<Item, ExtraModels.Key> models = ImmutableMap.of(
            FairyLightItems.TRIANGLE_PENNANT, ExtraModels.TRIANGLE_PENNANT,
            FairyLightItems.SPEARHEAD_PENNANT, ExtraModels.SPEARHEAD_PENNANT,
            FairyLightItems.SWALLOWTAIL_PENNANT, ExtraModels.SWALLOWTAIL_PENNANT,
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
            final BufferSource source,
            final int packedLight,
            final int packedOverlay) {

        super.render(conn, catenary, delta, matrix, source, packedLight, packedOverlay);
        final Pennant[] currLights = conn.getFeatures();
        if (currLights != null) {
            final VertexConsumer buf = RenderConstants.atlasSolid(source);
            final int count = currLights.length;
            if (count == 0) {
                return;
            }
            for (int i = 0; i < count; i++) {
                final Pennant currPennant = currLights[i];
                final int color = currPennant.getColor();
                final float r = ((color >> 16) & 0xFF) / 255.0F;
                final float g = ((color >> 8) & 0xFF) / 255.0F;
                final float b = (color & 0xFF) / 255.0F;

                final ExtraModels.Baked model = ExtraModels.get(this.models.getOrDefault(currPennant.getItem(), ExtraModels.TRIANGLE_PENNANT));

                matrix.pushPose();
                place(matrix, currPennant, delta);
                matrix.pushPose();
                FastenerRenderer.renderBakedModel(model, matrix, buf, r, g, b, packedLight, packedOverlay);
                matrix.popPose();
                matrix.popPose();
            }
        }
    }

    /** Moves from the fastener to a pennant that hangs on the cord. */
    private static void place(final PoseStack matrix, final Pennant pennant, final float delta) {
        final Vec3 pos = pennant.getPoint(delta);
        matrix.translate(pos.x, pos.y, pos.z);
        matrix.rotate(Axis.YP.rotation(-pennant.getYaw(delta)));
        matrix.rotate(Axis.ZP.rotation(pennant.getPitch(delta)));
        matrix.rotate(Axis.XP.rotation(pennant.getRoll(delta)));
    }

    /** Writes the text on both sides of the pennants, one letter on each, in the middle of the cord. */
    public void submitText(final PennantBuntingConnection conn, final float delta, final PoseStack matrix, final SubmitNodeCollector collector, final int packedLight) {
        final Pennant[] pennants = conn.getFeatures();
        if (pennants == null || conn.getCatenary() == null) {
            return;
        }
        final int length = Math.min(conn.getText().length(), pennants.length);
        final StyledString text = conn.getText().substring(0, length);
        final int offset = (pennants.length - length) / 2;
        for (int i = 0; i < length; i++) {
            final Pennant pennant = pennants[offset + i];
            matrix.pushPose();
            place(matrix, pennant, delta);
            submitLetter(matrix, collector, pennant, packedLight, text, i, 1, delta);
            submitLetter(matrix, collector, pennant, packedLight, text, length - 1 - i, -1, delta);
            matrix.popPose();
        }
    }

    private static void submitLetter(
            final PoseStack matrix,
            final SubmitNodeCollector collector,
            final Pennant pennant,
            final int packedLight,
            final StyledString text,
            final int index,
            final int side,
            final float delta) {

        final Font font = Minecraft.getInstance().font;
        final FormattedCharSequence letter = text.substring(index, index + 1).toTextText().getVisualOrderText();
        final Vector3f normal = new Vector3f(0.0F, 0.0F, side)
                .rotateX(pennant.getRoll(delta))
                .rotateZ(pennant.getPitch(delta))
                .rotateY(pennant.getYaw(delta));
        final float brightness = diffuseLight(normal.x(), normal.y(), normal.z());
        final int color = ARGB.scaleRGB(ARGB.opaque(StyledString.getColor(text.styleAt(index).getColor())), brightness);
        matrix.pushPose();
        matrix.translate(0.0F, -0.25F, 0.04F * side);
        final float s = 0.03075F;
        matrix.scale(s * side, -s, s);
        collector.submitText(matrix, -(font.width(letter) - 1.0F) / 2.0F, -4.0F, shaded(letter, color), false, Font.DisplayMode.NORMAL, packedLight, color, 0, 0);
        matrix.popPose();
    }

    /** The color of a style wins over the color of the draw call, so the shaded color has to be put in the style. */
    private static FormattedCharSequence shaded(final FormattedCharSequence letter, final int color) {
        return sink -> letter.accept((position, style, codepoint) -> sink.accept(position, style.withColor(color & 0xFFFFFF), codepoint));
    }

    public static float diffuseLight(float p_144949_, float p_144950_, float p_144951_) {
        return Math.min(p_144949_ * p_144949_ * 0.6F + p_144950_ * p_144950_ * ((3.0F + p_144950_) / 4.0F) + p_144951_ * p_144951_ * 0.8F, 1.0F);
    }


    public static LayerDefinition wireLayer() {
        return WireModel.createLayer(0, 17, 1);
    }
}
