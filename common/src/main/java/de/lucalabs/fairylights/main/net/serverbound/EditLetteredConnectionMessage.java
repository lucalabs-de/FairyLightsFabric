package de.lucalabs.fairylights.main.net.serverbound;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.connection.Connection;
import de.lucalabs.fairylights.main.connection.Lettered;
import de.lucalabs.fairylights.main.net.ConnectionReference;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public record EditLetteredConnectionMessage(ConnectionReference connection, CompoundTag text) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<EditLetteredConnectionMessage> TYPE = new CustomPacketPayload.Type<>(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "edit_lettered_connection"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EditLetteredConnectionMessage> CODEC = StreamCodec.composite(
            ConnectionReference.CODEC, EditLetteredConnectionMessage::connection,
            ByteBufCodecs.COMPOUND_TAG, EditLetteredConnectionMessage::text,
            EditLetteredConnectionMessage::new);

    public static EditLetteredConnectionMessage create(final Connection connection, final StyledString text) {
        return new EditLetteredConnectionMessage(ConnectionReference.of(connection), StyledString.serialize(text));
    }

    @Override
    public CustomPacketPayload.Type<EditLetteredConnectionMessage> type() {
        return TYPE;
    }

    public static void apply(final EditLetteredConnectionMessage message, final ServerPlayer player) {
        final StyledString text = StyledString.deserialize(message.text());
        player.level().getServer().execute(() -> message.connection().findLettered(player.level()).ifPresent(connection -> {
            final Lettered lettered = (Lettered) connection;
            if (connection.isModifiable(player) && lettered.isSupportedText(text)) {
                lettered.setText(text);
            }
        }));
    }
}
