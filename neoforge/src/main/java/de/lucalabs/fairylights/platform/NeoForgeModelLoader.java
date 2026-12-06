package de.lucalabs.fairylights.platform;

import de.lucalabs.fairylights.client.model.ModelLoader;
import de.lucalabs.fairylights.client.renderer.ExtraModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvableModel;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.model.standalone.UnbakedStandaloneModel;

import java.util.HashMap;
import java.util.Map;

public class NeoForgeModelLoader implements ModelLoader {
    private static final Map<ExtraModels.Key, StandaloneModelKey<ExtraModels.Baked>> KEYS = new HashMap<>();

    static {
        for (final ExtraModels.Key key : ExtraModels.ALL) {
            KEYS.put(key, new StandaloneModelKey<>(() -> key.id().toString()));
        }
    }

    /**
     * Registers all {@link ExtraModels} as standalone models.
     */
    public static void register(final ModelEvent.RegisterStandalone event) {
        KEYS.forEach((key, neoKey) -> event.register(neoKey, unbaked(key)));
    }

    @Override
    public ExtraModels.Baked get(final ExtraModels.Key key) {
        final StandaloneModelKey<ExtraModels.Baked> neoKey = KEYS.get(key);
        if (neoKey == null) {
            throw new IllegalArgumentException("Unknown extra model " + key.id());
        }
        return Minecraft.getInstance().getModelManager().getStandaloneModel(neoKey);
    }

    private static UnbakedStandaloneModel<ExtraModels.Baked> unbaked(final ExtraModels.Key key) {
        return new UnbakedStandaloneModel<>() {
            @Override
            public void resolveDependencies(final ResolvableModel.Resolver resolver) {
                resolver.markDependency(key.id());
            }

            @Override
            public ExtraModels.Baked bake(final ModelBaker baker, final ModelDebugName name) {
                return ExtraModels.bake(baker, key.id());
            }
        };
    }
}
