package de.lucalabs.fairylights.entity;

import de.lucalabs.fairylights.FairyLights;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class FairyLightEntities {

    public static final EntityType<FenceFastenerEntity> FASTENER = register("fastener", key ->
            EntityType.Builder.<FenceFastenerEntity>of(FenceFastenerEntity::new, MobCategory.MISC)
                    .sized(1.15F, 2.8F)
                    .eyeHeight(1.0F)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build(key)
    );

    private FairyLightEntities() {
    }

    private static <T extends Entity> EntityType<T> register(final String name, final Function<ResourceKey<EntityType<?>>, EntityType<T>> factory) {
        final ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(FairyLights.ID, name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, factory.apply(key));
    }

    public static void initialize() {
        FairyLights.LOGGER.info("Registering entities");
    }
}
