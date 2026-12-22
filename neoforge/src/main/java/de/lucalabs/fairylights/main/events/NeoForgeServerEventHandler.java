package de.lucalabs.fairylights.main.events;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.minecraft.server.level.ServerLevel;
import de.lucalabs.fairylights.main.jingle.Jingles;
import de.lucalabs.fairylights.main.jingle.JingleManager;
import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.entity.FenceFastenerEntity;
import de.lucalabs.fairylights.main.net.FastenerSyncPayload;
import de.lucalabs.fairylights.platform.Services;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Game-bus event handling: forwards NeoForge events to the common {@link ServerEventHandler}. Auto-registered via
 * {@link EventBusSubscriber}. Also performs the initial fastener sync for entities/players when a client starts
 * tracking them (the ongoing sync runs from {@code NeoForgeFastenerKey#syncFor}).
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class NeoForgeServerEventHandler {

    private NeoForgeServerEventHandler() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
        final InteractionResult result = ServerEventHandler.onRightClickBlock(
                event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
        // Same semantics as Fabric's UseBlockCallback: anything but PASS stops further processing.
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public static void onAddReloadListeners(final AddServerReloadListenersEvent event) {
        event.addListener(JingleManager.ID, JingleManager.INSTANCE);
    }

    @SubscribeEvent
    public static void onStartLevelTick(final LevelTickEvent.Pre event) {
        if (event.getLevel() instanceof final ServerLevel level) {
            Jingles.startLevelTick(level);
        }
    }

    @SubscribeEvent
    public static void onEndLevelTick(final LevelTickEvent.Post event) {
        if (event.getLevel() instanceof final ServerLevel level) {
            Jingles.endLevelTick(level);
        }
    }

    @SubscribeEvent
    public static void onChangeDimension(final PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof final ServerPlayer player) {
            ServerEventHandler.onPlayerChangeLevel(player, player.level());
        }
    }

    @SubscribeEvent
    public static void onStartTracking(final PlayerEvent.StartTracking event) {
        final Entity target = event.getTarget();
        if ((target instanceof FenceFastenerEntity || target instanceof Player) && event.getEntity() instanceof final ServerPlayer watcher) {
            Services.COMPONENTS.maybeGet(target, Services.KEYS.FASTENER()).ifPresent(fastener -> {
                final CompoundTag tag = new CompoundTag();
                fastener.writeToNbt(tag);
                PacketDistributor.sendToPlayer(watcher, new FastenerSyncPayload(target.getId(), tag));
            });
        }
    }
}
