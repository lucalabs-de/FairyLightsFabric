package de.lucalabs.fairylights.client.model;

import de.lucalabs.fairylights.client.renderer.ExtraModels;

/**
 * Gives access to the standalone (non block/item) models listed in {@link ExtraModels}.
 * The loader specific implementation is responsible for loading and baking them alongside the vanilla models.
 */
public interface ModelLoader {
    ExtraModels.Baked get(ExtraModels.Key key);
}
