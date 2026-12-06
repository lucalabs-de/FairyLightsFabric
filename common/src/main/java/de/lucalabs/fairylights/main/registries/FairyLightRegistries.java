package de.lucalabs.fairylights.main.registries;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.connection.ConnectionType;
import de.lucalabs.fairylights.main.string.StringType;
import de.lucalabs.fairylights.platform.Services;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

public final class FairyLightRegistries {

    private static final Identifier CONNECTION_TYPE_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "connection_type");
    private static final Identifier STRING_TYPE_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "string_type");

    public static final ResourceKey<Registry<ConnectionType<?>>> CONNECTION_TYPE_KEY
            = ResourceKey.createRegistryKey(CONNECTION_TYPE_ID);
    public static final Registry<ConnectionType<?>> CONNECTION_TYPES
            = Services.PLATFORM.createRegistry(CONNECTION_TYPE_KEY);

    public static final ResourceKey<Registry<StringType>> STRING_TYPE_KEY
            = ResourceKey.createRegistryKey(STRING_TYPE_ID);
    public static final Registry<StringType> STRING_TYPES
            = Services.PLATFORM.createRegistry(STRING_TYPE_KEY);

    private FairyLightRegistries() {}

    public static void initialize() {
       Constants.LOG.info("Initializing custom registries");
    }
}
