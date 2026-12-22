package de.lucalabs.fairylights.client.renderer.block.entity;

import de.lucalabs.fairylights.client.renderer.RenderConstants.BufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.lucalabs.fairylights.client.renderer.ExtraModels;
import de.lucalabs.fairylights.client.renderer.FairyLightModelLayers;
import de.lucalabs.fairylights.client.renderer.RenderConstants;
import de.lucalabs.fairylights.main.connection.LetterBuntingConnection;
import de.lucalabs.fairylights.main.feature.Letter;
import de.lucalabs.fairylights.main.util.Curve;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.phys.Vec3;

public class LetterBuntingRenderer extends ConnectionRenderer<LetterBuntingConnection> {
    public LetterBuntingRenderer(final Function<ModelLayerLocation, ModelPart> baker) {
        super(baker, FairyLightModelLayers.LETTER_WIRE);
    }

    public static LayerDefinition wireLayer() {
        return WireModel.createLayer(0, 17, 1);
    }

    @Override
    protected void render(final LetterBuntingConnection conn, final Curve catenary, final float delta, final PoseStack matrix, final BufferSource source, final int packedLight, final int packedOverlay) {
        super.render(conn, catenary, delta, matrix, source, packedLight, packedOverlay);
        final Letter[] letters = conn.getLetters();
        if (letters == null) {
            return;
        }
        final int count = letters.length;
        if (count == 0) {
            return;
        }
        final VertexConsumer buf = RenderConstants.atlasSolid(source);
        for (final Letter letter : letters) {
            final ExtraModels.Key key = ExtraModels.LETTERS.get(letter.getLetter());
            if (key == null) {
                continue;
            }
            final int color = StyledString.getColor(letter.getStyle().getColor());
            final float r = ((color >> 16) & 0xFF) / 255.0F;
            final float g = ((color >> 8) & 0xFF) / 255.0F;
            final float b = (color & 0xFF) / 255.0F;
            final Vec3 pos = letter.getPoint(delta);
            matrix.pushPose();
            matrix.translate(pos.x, pos.y, pos.z);
            matrix.rotate(Axis.YP.rotation(-letter.getYaw(delta)));
            matrix.rotate(Axis.ZP.rotation(letter.getPitch(delta)));
            matrix.rotate(Axis.XP.rotation(letter.getRoll(delta)));
            matrix.translate(-0.5F, -1.0F - 0.5F / 16.0F, -0.5F);
            FastenerRenderer.renderBakedModel(ExtraModels.get(key), matrix, buf, r, g, b, packedLight, packedOverlay);
            matrix.popPose();
        }
    }
}
