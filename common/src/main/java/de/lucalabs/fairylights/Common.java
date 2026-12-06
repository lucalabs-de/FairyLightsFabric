package de.lucalabs.fairylights;

import de.lucalabs.fairylights.main.blocks.FairyLightBlocks;
import de.lucalabs.fairylights.main.blocks.entity.FairyLightBlockEntities;
import de.lucalabs.fairylights.main.connection.ConnectionTypes;
import de.lucalabs.fairylights.main.creativetabs.FairyLightItemGroups;
import de.lucalabs.fairylights.main.entity.FairyLightEntities;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.main.items.crafting.FairyLightCraftingRecipes;
import de.lucalabs.fairylights.main.registries.FairyLightRegistries;
import de.lucalabs.fairylights.main.sounds.FairyLightSounds;
import de.lucalabs.fairylights.main.string.StringTypes;
import de.lucalabs.fairylights.main.util.Tags;
import net.minecraft.resources.Identifier;

// This class is part of the common project meaning it is shared between all supported loaders. Code written here can only
// import and access the vanilla codebase, libraries used by vanilla, and optionally third party libraries that provide
// common compatible binaries. Loader specific functionality is accessed through the services in
// de.lucalabs.fairylights.platform.Services.
public final class Common {
    private Common() {
    }

    /**
     * Registers all of the mod's content. Called by the loader specific entrypoints.
     */
    public static void init() {
        Tags.initialize();

        FairyLightSounds.initialize();
        FairyLightEntities.initialize();
        FairyLightBlockEntities.initialize();
        FairyLightRegistries.initialize();
        FairyLightItems.initialize();
        FairyLightBlocks.initialize();
        FairyLightCraftingRecipes.initialize();
        FairyLightItemGroups.initialize();

        ConnectionTypes.initialize();
        StringTypes.initialize();
    }

    public static Identifier id(final String path) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
}
