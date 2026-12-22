package de.lucalabs.fairylights.main.net.clientbound;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.connection.HangingLightsConnection;
import de.lucalabs.fairylights.main.jingle.Jingle;
import de.lucalabs.fairylights.main.net.ConnectionReference;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public record JingleMessage(ConnectionReference connection, int lightOffset, Jingle jingle) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<JingleMessage> TYPE = new CustomPacketPayload.Type<>(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "jingle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, JingleMessage> CODEC = StreamCodec.composite(
            ConnectionReference.CODEC, JingleMessage::connection,
            ByteBufCodecs.VAR_INT, JingleMessage::lightOffset,
            Jingle.STREAM_CODEC, JingleMessage::jingle,
            JingleMessage::new);

    public static JingleMessage create(final HangingLightsConnection connection, final int lightOffset, final Jingle jingle) {
        return new JingleMessage(ConnectionReference.of(connection), lightOffset, jingle);
    }

    @Override
    public CustomPacketPayload.Type<JingleMessage> type() {
        return TYPE;
    }

    /** Runs on the client. */
    public static void apply(final JingleMessage message, final Level world) {
        message.connection().find(world, HangingLightsConnection.class)
                .ifPresent(connection -> connection.play(message.jingle(), message.lightOffset()));
    }
}
