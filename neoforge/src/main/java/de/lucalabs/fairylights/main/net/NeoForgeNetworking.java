package de.lucalabs.fairylights.main.net;

import de.lucalabs.fairylights.main.net.clientbound.JingleMessage;
import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.client.gui.LetteredConnectionEditor;
import de.lucalabs.fairylights.main.net.clientbound.OpenEditLetteredConnectionScreenMessage;
import de.lucalabs.fairylights.main.net.serverbound.EditLetteredConnectionMessage;
import de.lucalabs.fairylights.main.net.serverbound.InteractionConnectionMessage;
import de.lucalabs.fairylights.platform.Services;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NeoForgeNetworking {

    private NeoForgeNetworking() {
    }

    public static void init(final IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, NeoForgeNetworking::register);
    }

    private static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(Constants.MOD_ID);
        registrar.playToServer(
                InteractionConnectionMessage.TYPE,
                InteractionConnectionMessage.CODEC,
                NeoForgeNetworking::handleInteraction);
        registrar.playToServer(
                EditLetteredConnectionMessage.TYPE,
                EditLetteredConnectionMessage.CODEC,
                NeoForgeNetworking::handleEdit);
        registrar.playToClient(
                JingleMessage.TYPE,
                JingleMessage.CODEC,
                (message, context) -> JingleMessage.apply(message, context.player().level()));
        registrar.playToClient(
                OpenEditLetteredConnectionScreenMessage.TYPE,
                OpenEditLetteredConnectionScreenMessage.CODEC,
                (message, context) -> LetteredConnectionEditor.open(message));
        registrar.playToClient(
                FastenerSyncPayload.TYPE,
                FastenerSyncPayload.CODEC,
                NeoForgeNetworking::handleFastenerSync);
    }

    private static void handleInteraction(final InteractionConnectionMessage message, final IPayloadContext context) {
        if (context.player() instanceof final ServerPlayer player) {
            InteractionConnectionMessage.apply(message, player);
        }
    }

    private static void handleEdit(final EditLetteredConnectionMessage message, final IPayloadContext context) {
        if (context.player() instanceof final ServerPlayer player) {
            EditLetteredConnectionMessage.apply(message, player);
        }
    }

    private static void handleFastenerSync(final FastenerSyncPayload payload, final IPayloadContext context) {
        final Entity entity = context.player().level().getEntity(payload.entityId());
        if (entity != null) {
            Services.COMPONENTS.maybeGet(entity, Services.KEYS.FASTENER())
                    .ifPresent(fastener -> fastener.readFromNbt(payload.fastener()));
        }
    }
}
