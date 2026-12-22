package de.lucalabs.fairylights;

import net.minecraft.server.packs.PackType;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import de.lucalabs.fairylights.main.net.clientbound.JingleMessage;
import de.lucalabs.fairylights.main.jingle.Jingles;
import de.lucalabs.fairylights.main.jingle.JingleManager;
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

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(JingleManager.ID, JingleManager.INSTANCE);
        ServerTickEvents.START_LEVEL_TICK.register(Jingles::startLevelTick);
        ServerTickEvents.END_LEVEL_TICK.register(Jingles::endLevelTick);

        PayloadTypeRegistry.serverboundPlay().register(InteractionConnectionMessage.TYPE, InteractionConnectionMessage.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EditLetteredConnectionMessage.TYPE, EditLetteredConnectionMessage.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(JingleMessage.TYPE, JingleMessage.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenEditLetteredConnectionScreenMessage.TYPE, OpenEditLetteredConnectionScreenMessage.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(EditLetteredConnectionMessage.TYPE,
                (message, context) -> EditLetteredConnectionMessage.apply(message, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(InteractionConnectionMessage.TYPE,
                (message, context) -> InteractionConnectionMessage.apply(message, context.player()));
    }
}
