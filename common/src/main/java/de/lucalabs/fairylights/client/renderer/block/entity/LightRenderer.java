package de.lucalabs.fairylights.client.renderer.block.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.lucalabs.fairylights.main.feature.light.Light;
import de.lucalabs.fairylights.main.feature.light.LightBehavior;
import de.lucalabs.fairylights.main.items.LightVariant;
import de.lucalabs.fairylights.main.items.SimpleLightVariant;
import de.lucalabs.fairylights.client.model.light.*;
import de.lucalabs.fairylights.client.renderer.FairyLightModelLayers;
import de.lucalabs.fairylights.client.renderer.RenderConstants;
import de.lucalabs.fairylights.main.util.MathHelper;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import de.lucalabs.fairylights.client.renderer.RenderConstants.BufferSource;

public class LightRenderer {
    private final LightModelProvider<LightBehavior> defaultLight = LightModelProvider.of(new DefaultModel());
    private final Map<LightVariant<?>, LightModelProvider<?>> lights;

    public LightRenderer(final Function<ModelLayerLocation, ModelPart> baker) {
        lights = new ImmutableMap.Builder<LightVariant<?>, LightModelProvider<?>>()
                .put(
                        SimpleLightVariant.FAIRY_LIGHT,
                        LightModelProvider.of(new FairyLightModel(baker.apply(FairyLightModelLayers.FAIRY_LIGHT))))
                .put(
                        SimpleLightVariant.INCANDESCENT_LIGHT,
                        LightModelProvider.of(new IncandescentLightModel(baker.apply(FairyLightModelLayers.INCANDESCENT_LIGHT))))
                .put(
                        SimpleLightVariant.PAPER_LANTERN,
                        LightModelProvider.of(new PaperLanternModel(baker.apply(FairyLightModelLayers.PAPER_LANTERN))))
                .put(
                        SimpleLightVariant.ORB_LANTERN,
                        LightModelProvider.of(new OrbLanternModel(baker.apply(FairyLightModelLayers.ORB_LANTERN))))
                .put(
                        SimpleLightVariant.FLOWER_LIGHT,
                        LightModelProvider.of(new FlowerLightModel(baker.apply(FairyLightModelLayers.FLOWER_LIGHT))))
                .put(
                        SimpleLightVariant.CANDLE_LANTERN_LIGHT,
                        LightModelProvider.of(new ColorCandleLanternModel(baker.apply(FairyLightModelLayers.CANDLE_LANTERN_LIGHT))))
                .put(
                        SimpleLightVariant.OIL_LANTERN_LIGHT,
                        LightModelProvider.of(new ColorOilLanternModel(baker.apply(FairyLightModelLayers.OIL_LANTERN_LIGHT))))
                .put(
                        SimpleLightVariant.JACK_O_LANTERN,
                        LightModelProvider.of(new JackOLanternLightModel(baker.apply(FairyLightModelLayers.JACK_O_LANTERN))))
                .put(
                        SimpleLightVariant.SKULL_LIGHT,
                        LightModelProvider.of(new SkullLightModel(baker.apply(FairyLightModelLayers.SKULL_LIGHT))))
                .put(
                        SimpleLightVariant.GHOST_LIGHT,
                        LightModelProvider.of(new GhostLightModel(baker.apply(FairyLightModelLayers.GHOST_LIGHT))))
                .put(
                        SimpleLightVariant.SPIDER_LIGHT,
                        LightModelProvider.of(new SpiderLightModel(baker.apply(FairyLightModelLayers.SPIDER_LIGHT))))
                .put(
                        SimpleLightVariant.WITCH_LIGHT,
                        LightModelProvider.of(new WitchLightModel(baker.apply(FairyLightModelLayers.WITCH_LIGHT))))
                .put(
                        SimpleLightVariant.SNOWFLAKE_LIGHT,
                        LightModelProvider.of(new SnowflakeLightModel(baker.apply(FairyLightModelLayers.SNOWFLAKE_LIGHT))))
                .put(
                        SimpleLightVariant.HEART_LIGHT,
                        LightModelProvider.of(new HeartLightModel(baker.apply(FairyLightModelLayers.HEART_LIGHT))))
                .put(
                        SimpleLightVariant.MOON_LIGHT,
                        LightModelProvider.of(new MoonLightModel(baker.apply(FairyLightModelLayers.MOON_LIGHT))))
                .put(
                        SimpleLightVariant.STAR_LIGHT,
                        LightModelProvider.of(new StarLightModel(baker.apply(FairyLightModelLayers.STAR_LIGHT))))
                .put(
                        SimpleLightVariant.ICICLE_LIGHTS,
                        LightModelProvider.of(
                                new IcicleLightsModel[]{
                                        new IcicleLightsModel(baker.apply(FairyLightModelLayers.ICICLE_LIGHTS_1), 1),
                                        new IcicleLightsModel(baker.apply(FairyLightModelLayers.ICICLE_LIGHTS_2), 2),
                                        new IcicleLightsModel(baker.apply(FairyLightModelLayers.ICICLE_LIGHTS_3), 3),
                                        new IcicleLightsModel(baker.apply(FairyLightModelLayers.ICICLE_LIGHTS_4), 4)
                                },
                                (models, i) -> models[i < 0 ? 3 : MathHelper.mod(MathHelper.hash(i), 4)]
                        ))
                .put(
                        SimpleLightVariant.METEOR_LIGHT,
                        LightModelProvider.of(new MeteorLightModel(baker.apply(FairyLightModelLayers.METEOR_LIGHT))))
                .put(
                        SimpleLightVariant.OIL_LANTERN,
                        LightModelProvider.of(new OilLanternModel(baker.apply(FairyLightModelLayers.OIL_LANTERN)))
                )
                .put(
                        SimpleLightVariant.CANDLE_LANTERN,
                        LightModelProvider.of(new CandleLanternModel(baker.apply(FairyLightModelLayers.CANDLE_LANTERN))))
                .build();
    }

    public Data start(final BufferSource source) {
        return new Data(
                RenderConstants.solid(source),
                upwardNormal(RenderConstants.translucent(source)));
    }

    private static VertexConsumer upwardNormal(final VertexConsumer buf) {
        return new ForwardingVertexConsumer() {
            @Override
            protected VertexConsumer delegate() {
                return buf;
            }

            @Override
            public VertexConsumer setNormal(float x, float y, float z) {
                return super.setNormal(0.0F, 1.0F, 0.0F);
            }
        };
    }

    public <T extends LightBehavior> LightModel<T> getModel(final Light<?> light, final int index) {
        return this.getModel(light.getVariant(), index);
    }

    @SuppressWarnings("unchecked")
    public <T extends LightBehavior> LightModel<T> getModel(final LightVariant<?> variant, final int index) {
        return (LightModel<T>) this.lights.getOrDefault(variant, this.defaultLight).get(index);
    }

    public void render(final PoseStack matrix, final Data data, final Light<?> light, final int index, final float delta, final int packedLight, final int packedOverlay) {
        this.render(matrix, data, light, this.getModel(light, index), delta, packedLight, packedOverlay);
    }

    public <T extends LightBehavior> void render(final PoseStack matrix, final Data data, final Light<T> light, final LightModel<T> model, final float delta, final int packedLight, final int packedOverlay) {
        model.animate(light, light.getBehavior(), delta);
        model.renderToBuffer(matrix, data.solid, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        model.renderTranslucent(matrix, data.translucent, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 0.0F);
        model.renderTranslucent(matrix, data.translucent, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    interface LightModelProvider<T extends LightBehavior> {
        static <T extends LightBehavior> LightModelProvider<T> of(final LightModel<T> model) {
            return i -> model;
        }

        static <T extends LightBehavior> LightModelProvider<T> of(final Supplier<LightModel<T>> model) {
            return i -> model.get();
        }

        static <T extends LightBehavior, D> LightModelProvider<T> of(final D data, final BiFunction<? super D, Integer, LightModel<T>> function) {
            return i -> function.apply(data, i);
        }

        LightModel<T> get(final int index);
    }

    static class DefaultModel extends LightModel<LightBehavior> {
        private static final ModelPart EMPTY = new ModelPart(List.of(), Map.of());

        public DefaultModel() {
            super(new ModelPart(List.of(), Map.of(
                    "lit", EMPTY,
                    "lit_tint", EMPTY,
                    "lit_tint_glow", EMPTY,
                    "unlit", EMPTY
            )));
        }

        public void renderToBuffer(
                final PoseStack matrix,
                final VertexConsumer builder,
                final int light,
                final int overlay,
                final float r,
                final float g,
                final float b,
                final float a) {
        }
    }

    public record Data(VertexConsumer solid, VertexConsumer translucent) {
    }

}
