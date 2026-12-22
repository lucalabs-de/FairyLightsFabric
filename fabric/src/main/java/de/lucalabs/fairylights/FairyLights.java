package de.lucalabs.fairylights;

import de.lucalabs.fairylights.main.events.ServerEventHandler;
import de.lucalabs.fairylights.main.net.clientbound.OpenEditLetteredConnectionScreenMessage;
import de.lucalabs.fairylights.main.net.serverbound.EditLetteredConnectionMessage;
import de.lucalabs.fairylights.main.net.serverbound.InteractionConnectionMessage;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class FairyLights implements ModInitializer {

    @Override
    public void onInitialize() {
        Constants.LOG.info("initializing event listener");
        UseBlockCallback.EVENT.register(ServerEventHandler::onRightClickBlock);
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(
                (player, origin, destination) -> ServerEventHandler.onPlayerChangeLevel(player, destination));

        Common.init();

        PayloadTypeRegistry.serverboundPlay().register(InteractionConnectionMessage.TYPE, InteractionConnectionMessage.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EditLetteredConnectionMessage.TYPE, EditLetteredConnectionMessage.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenEditLetteredConnectionScreenMessage.TYPE, OpenEditLetteredConnectionScreenMessage.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(EditLetteredConnectionMessage.TYPE,
                (message, context) -> EditLetteredConnectionMessage.apply(message, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(InteractionConnectionMessage.TYPE,
                (message, context) -> InteractionConnectionMessage.apply(message, context.player()));
    }
}
