package de.lucalabs.fairylights.main.net.clientbound;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.connection.Connection;
import de.lucalabs.fairylights.main.net.ConnectionReference;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record OpenEditLetteredConnectionScreenMessage(ConnectionReference connection) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenEditLetteredConnectionScreenMessage> TYPE = new CustomPacketPayload.Type<>(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "open_edit_lettered_connection_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenEditLetteredConnectionScreenMessage> CODEC =
            ConnectionReference.CODEC.map(OpenEditLetteredConnectionScreenMessage::new, OpenEditLetteredConnectionScreenMessage::connection);

    public static OpenEditLetteredConnectionScreenMessage create(final Connection connection) {
        return new OpenEditLetteredConnectionScreenMessage(ConnectionReference.of(connection));
    }

    @Override
    public CustomPacketPayload.Type<OpenEditLetteredConnectionScreenMessage> type() {
        return TYPE;
    }
}
