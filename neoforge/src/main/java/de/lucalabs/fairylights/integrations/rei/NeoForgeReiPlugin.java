package de.lucalabs.fairylights.integrations.rei;

import me.shedaniel.rei.forge.REIPluginClient;

/**
 * REI on NeoForge discovers client plugins by this annotation (Fabric uses the rei_client entrypoint instead).
 * The plugin itself is loader independent and lives in common.
 */
@REIPluginClient
public class NeoForgeReiPlugin extends FairyLightReiPlugin {
}
