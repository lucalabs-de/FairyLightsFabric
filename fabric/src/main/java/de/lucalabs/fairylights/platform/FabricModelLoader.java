package de.lucalabs.fairylights.platform;

import de.lucalabs.fairylights.client.model.ModelLoader;
import de.lucalabs.fairylights.client.renderer.ExtraModels;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;

import java.util.HashMap;
import java.util.Map;

public class FabricModelLoader implements ModelLoader {
    private static final Map<ExtraModels.Key, ExtraModelKey<ExtraModels.Baked>> KEYS = new HashMap<>();

    static {
        for (final ExtraModels.Key key : ExtraModels.ALL) {
            KEYS.put(key, ExtraModelKey.create());
        }
    }

    /**
     * Registers all {@link ExtraModels} with Fabric's model loading API. Must be called during client initialization.
     */
    public static void register() {
        ModelLoadingPlugin.register(context -> KEYS.forEach((key, fabricKey) -> context.addModel(fabricKey, unbaked(key))));
    }

    @Override
    public ExtraModels.Baked get(final ExtraModels.Key key) {
        final ExtraModelKey<ExtraModels.Baked> fabricKey = KEYS.get(key);
        if (fabricKey == null) {
            throw new IllegalArgumentException("Unknown extra model " + key.id());
        }
        return Minecraft.getInstance().getModelManager().getModel(fabricKey);
    }

    private static UnbakedExtraModel<ExtraModels.Baked> unbaked(final ExtraModels.Key key) {
        return new UnbakedExtraModel<>() {
            @Override
            public void resolveDependencies(final ResolvableModel.Resolver resolver) {
                resolver.markDependency(key.id());
            }

            @Override
            public ExtraModels.Baked bake(final ModelBaker baker) {
                return ExtraModels.bake(baker, key.id());
            }
        };
    }
}
