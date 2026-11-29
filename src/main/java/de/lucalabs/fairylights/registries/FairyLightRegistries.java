package de.lucalabs.fairylights.registries;

import de.lucalabs.fairylights.FairyLights;
import de.lucalabs.fairylights.connection.ConnectionType;
import de.lucalabs.fairylights.string.StringType;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class FairyLightRegistries {

    private static final ResourceLocation CONNECTION_TYPE_ID = new ResourceLocation(FairyLights.ID, "connection_type");
    private static final ResourceLocation STRING_TYPE_ID = new ResourceLocation(FairyLights.ID, "string_type");

    public static final ResourceKey<Registry<ConnectionType<?>>> CONNECTION_TYPE_KEY
            = ResourceKey.createRegistryKey(CONNECTION_TYPE_ID);
    public static final Registry<ConnectionType<?>> CONNECTION_TYPES
            = FabricRegistryBuilder.createSimple(CONNECTION_TYPE_KEY).buildAndRegister();

    public static final ResourceKey<Registry<StringType>> STRING_TYPE_KEY
            = ResourceKey.createRegistryKey(STRING_TYPE_ID);
    public static final Registry<StringType> STRING_TYPES
            = FabricRegistryBuilder.createSimple(STRING_TYPE_KEY).buildAndRegister();

    private FairyLightRegistries() {}

    public static void initialize() {
       FairyLights.LOGGER.info("Initializing custom registries");
    }
}
