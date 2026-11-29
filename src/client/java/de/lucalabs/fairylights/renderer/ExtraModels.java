package de.lucalabs.fairylights.renderer;

import de.lucalabs.fairylights.FairyLights;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;

public final class ExtraModels {
    public record Baked(QuadCollection quads, ItemTransforms transforms) {}

    public static final ExtraModelKey<Baked> FENCE_FASTENER = ExtraModelKey.create();
    public static final ExtraModelKey<Baked> TRIANGLE_PENNANT = ExtraModelKey.create();
    public static final ExtraModelKey<Baked> SQUARE_PENNANT = ExtraModelKey.create();

    private ExtraModels() {}

    public static void register() {
        ModelLoadingPlugin.register(context -> {
            context.addModel(FENCE_FASTENER, unbaked("block/fence_fastener"));
            context.addModel(TRIANGLE_PENNANT, unbaked("entity/triangle_pennant"));
            context.addModel(SQUARE_PENNANT, unbaked("entity/square_pennant"));
        });
    }

    public static Baked get(final ExtraModelKey<Baked> key) {
        return Minecraft.getInstance().getModelManager().getModel(key);
    }

    private static UnbakedExtraModel<Baked> unbaked(final String path) {
        final Identifier id = Identifier.fromNamespaceAndPath(FairyLights.ID, path);
        return new UnbakedExtraModel<>() {
            @Override
            public void resolveDependencies(final ResolvableModel.Resolver resolver) {
                resolver.markDependency(id);
            }

            @Override
            public Baked bake(final ModelBaker baker) {
                final ResolvedModel model = baker.getModel(id);
                return new Baked(
                        model.bakeTopGeometry(model.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY),
                        model.getTopTransforms());
            }
        };
    }
}
