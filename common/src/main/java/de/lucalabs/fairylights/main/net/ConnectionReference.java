package de.lucalabs.fairylights.main.net;

import de.lucalabs.fairylights.main.connection.Connection;
import de.lucalabs.fairylights.main.connection.Lettered;
import de.lucalabs.fairylights.main.fastener.FastenerType;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;

/**
 * Names a connection over the network by the fastener that holds it and its id.
 */
public record ConnectionReference(CompoundTag fastener, UUID connectionId) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ConnectionReference> CODEC = StreamCodec.composite(
            ByteBufCodecs.COMPOUND_TAG, ConnectionReference::fastener,
            UUIDUtil.STREAM_CODEC, ConnectionReference::connectionId,
            ConnectionReference::new);

    public static ConnectionReference of(final Connection connection) {
        return new ConnectionReference(FastenerType.serialize(connection.getFastener().createAccessor()), connection.getUUID());
    }

    /** The connection that carries a text, if this world still holds it. */
    public Optional<Connection> findLettered(final Level world) {
        return this.find(world).filter(Lettered.class::isInstance);
    }

    public <C extends Connection> Optional<C> find(final Level world, final Class<C> type) {
        return this.find(world).filter(type::isInstance).map(type::cast);
    }

    private Optional<Connection> find(final Level world) {
        return FastenerType.deserialize(this.fastener).get(world, false)
                .flatMap(f -> f.get(this.connectionId));
    }
}
