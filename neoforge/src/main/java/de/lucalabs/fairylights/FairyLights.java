package de.lucalabs.fairylights;

import de.lucalabs.fairylights.main.attachments.FairyLightsAttachments;
import de.lucalabs.fairylights.main.net.NeoForgeNetworking;
import de.lucalabs.fairylights.main.registries.FairyLightRegistries;
import de.lucalabs.fairylights.platform.NeoForgePlatformHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class FairyLights {

    private boolean contentRegistered = false;

    public FairyLights(final IEventBus modBus) {
        modBus.addListener(NewRegistryEvent.class, FairyLights::onNewRegistry);
        modBus.addListener(RegisterEvent.class, this::onRegister);
        FairyLightsAttachments.init(modBus);
        NeoForgeNetworking.init(modBus);
    }

    /**
     * The common module creates its custom registries (connection types, string types) in static initializers
     * through {@link de.lucalabs.fairylights.platform.services.IPlatformHelper#createRegistry}. Touching the class
     * creates them, then they are handed to NeoForge, which only accepts new registries during this event.
     */
    private static void onNewRegistry(final NewRegistryEvent event) {
        FairyLightRegistries.initialize();
        NeoForgePlatformHelper.registerCreatedRegistries(event);
    }

    /**
     * The common module registers eagerly in static initializers (a Fabric idiom). All registries are
     * simultaneously unfrozen during the RegisterEvent phase, so triggering those initializers from the
     * first RegisterEvent registers all content correctly.
     */
    private void onRegister(final RegisterEvent event) {
        if (this.contentRegistered) {
            return;
        }
        this.contentRegistered = true;
        Common.init();
    }
}
