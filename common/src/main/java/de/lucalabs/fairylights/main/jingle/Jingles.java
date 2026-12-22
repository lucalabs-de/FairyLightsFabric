package de.lucalabs.fairylights.main.jingle;

import de.lucalabs.fairylights.main.config.FairyLightsConfig;
import de.lucalabs.fairylights.main.connection.HangingLightsConnection;
import de.lucalabs.fairylights.main.fastener.Fastener;
import de.lucalabs.fairylights.main.feature.light.Light;
import de.lucalabs.fairylights.main.net.clientbound.JingleMessage;
import de.lucalabs.fairylights.platform.Services;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

/** Starts jingles on hanging lights: when a fastener is powered, and by chance at Christmas and Halloween. */
public final class Jingles {
    private static final int AVERAGE_TICKS_BETWEEN = 5 * 60 * 20;

    /** The fasteners seen during the ticks in which a level is about to pick a jingle. Only the server thread uses it. */
    private static final Map<ServerLevel, List<Fastener<?>>> PICKING = new HashMap<>();

    private Jingles() {
    }

    public static void startLevelTick(final ServerLevel level) {
        if (level.getRandom().nextInt(AVERAGE_TICKS_BETWEEN) == 0 && FairyLightsConfig.areJinglesEnabled() && seasonalLibrary() != null) {
            PICKING.put(level, new ArrayList<>());
        }
    }

    /** Called by every fastener that ticks. */
    public static void offer(final ServerLevel level, final Fastener<?> fastener) {
        final List<Fastener<?>> fasteners = PICKING.get(level);
        if (fasteners != null) {
            fasteners.add(fastener);
        }
    }

    public static void endLevelTick(final ServerLevel level) {
        final List<Fastener<?>> fasteners = PICKING.remove(level);
        final String library = seasonalLibrary();
        if (fasteners != null && library != null) {
            playSomewhere(level, fasteners, library);
        }
    }

    private static String seasonalLibrary() {
        if (CalendarEvent.CHRISTMAS.isOccurringNow()) {
            return JingleLibrary.CHRISTMAS;
        }
        return CalendarEvent.HALLOWEEN.isOccurringNow() ? JingleLibrary.HALLOWEEN : null;
    }

    /** Picks a connection that a player can hear and that is out of earshot of the ones already playing. */
    public static boolean playSomewhere(final ServerLevel level, final List<Fastener<?>> fasteners, final String library) {
        final int amplitude = FairyLightsConfig.getJingleAmplitude();
        final List<Vec3> playing = new ArrayList<>();
        final List<List<HangingLightsConnection>> silent = new ArrayList<>();
        for (final Fastener<?> fastener : fasteners) {
            final List<HangingLightsConnection> own = hangingLights(level, fastener);
            own.stream().filter(c -> !c.canCurrentlyPlayAJingle()).forEach(c -> playing.addAll(points(c)));
            own.removeIf(c -> !c.canCurrentlyPlayAJingle());
            if (!own.isEmpty() && !level.getEntitiesOfClass(Player.class, fastener.getBounds().inflate(amplitude)).isEmpty()) {
                silent.add(own);
            }
        }
        silent.forEach(own -> own.removeIf(c -> points(c).stream().anyMatch(p -> playing.stream().anyMatch(q -> p.distanceTo(q) <= amplitude))));
        silent.removeIf(List::isEmpty);
        if (silent.isEmpty()) {
            return false;
        }
        final RandomSource random = level.getRandom();
        final List<HangingLightsConnection> own = silent.get(random.nextInt(silent.size()));
        return play(level, own.get(random.nextInt(own.size())), library);
    }

    private static List<HangingLightsConnection> hangingLights(final ServerLevel level, final Fastener<?> fastener) {
        final List<HangingLightsConnection> lights = new ArrayList<>();
        fastener.getOwnConnections().forEach(connection -> {
            if (connection instanceof final HangingLightsConnection hanging && hanging.getDestination().get(level, false).isPresent()) {
                lights.add(hanging);
            }
        });
        return lights;
    }

    private static List<Vec3> points(final HangingLightsConnection connection) {
        final List<Vec3> points = new ArrayList<>();
        for (final Light<?> light : connection.getFeatures()) {
            points.add(light.getAbsolutePoint(connection.getFastener()));
        }
        return points;
    }

    /** Plays a random jingle of the library that fits on the lights. */
    public static boolean play(final ServerLevel level, final HangingLightsConnection connection, final String library) {
        final int lights = connection.getFeatures().length;
        final Jingle jingle = JingleManager.INSTANCE.get(library).getRandom(level.getRandom(), lights);
        if (jingle == null) {
            return false;
        }
        final int lightOffset = lights / 2 - jingle.getRange() / 2;
        connection.play(jingle, lightOffset);
        final JingleMessage message = JingleMessage.create(connection, lightOffset, jingle);
        for (final ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(connection.getFastener().getPos()), false)) {
            Services.PLATFORM.sendToPlayer(player, message);
        }
        return true;
    }
}
