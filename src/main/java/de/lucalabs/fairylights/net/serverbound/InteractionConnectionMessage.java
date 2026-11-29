package de.lucalabs.fairylights.net.serverbound;

import de.lucalabs.fairylights.FairyLights;
import de.lucalabs.fairylights.collision.Intersection;
import de.lucalabs.fairylights.connection.Connection;
import de.lucalabs.fairylights.connection.PlayerAction;
import de.lucalabs.fairylights.fastener.FastenerType;
import de.lucalabs.fairylights.fastener.accessor.FastenerAccessor;
import de.lucalabs.fairylights.feature.FeatureType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public record InteractionConnectionMessage(
        CompoundTag fastener,
        UUID connectionId,
        PlayerAction action,
        Vec3 hit,
        int featureType,
        int feature
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<InteractionConnectionMessage> TYPE = new CustomPacketPayload.Type<>(
            Identifier.fromNamespaceAndPath(FairyLights.ID, "interaction_connection"));

    public static final StreamCodec<RegistryFriendlyByteBuf, InteractionConnectionMessage> CODEC = StreamCodec.composite(
            ByteBufCodecs.COMPOUND_TAG, InteractionConnectionMessage::fastener,
            UUIDUtil.STREAM_CODEC, InteractionConnectionMessage::connectionId,
            ByteBufCodecs.idMapper(i -> PlayerAction.values()[i], PlayerAction::ordinal), InteractionConnectionMessage::action,
            Vec3.STREAM_CODEC, InteractionConnectionMessage::hit,
            ByteBufCodecs.VAR_INT, InteractionConnectionMessage::featureType,
            ByteBufCodecs.VAR_INT, InteractionConnectionMessage::feature,
            InteractionConnectionMessage::new);

    private static final float RANGE = (Connection.MAX_LENGTH + 1) * (Connection.MAX_LENGTH + 1);
    private static final float REACH = 6 * 6;

    public static InteractionConnectionMessage create(
            final Connection connection,
            final PlayerAction action,
            final Intersection intersection) {
        return new InteractionConnectionMessage(
                FastenerType.serialize(connection.getFastener().createAccessor()),
                connection.getUUID(),
                action,
                intersection.result(),
                intersection.featureType().getId(),
                intersection.feature().getId());
    }

    @Override
    public CustomPacketPayload.Type<InteractionConnectionMessage> type() {
        return TYPE;
    }

    public static void apply(final InteractionConnectionMessage message, final ServerPlayNetworking.Context context) {
        final var player = context.player();
        final FastenerAccessor accessor = FastenerType.deserialize(message.fastener());
        final FeatureType featureType = FeatureType.fromId(message.featureType());
        context.server().execute(() -> accessor.get(player.level(), false)
                .flatMap(f -> f.get(message.connectionId()))
                .ifPresent(connection -> {
                    final Vec3 hit = message.hit();
                    if (connection.isModifiable(player)
                            && player.distanceToSqr(Vec3.atLowerCornerOf(connection.getFastener().getPos())) < RANGE
                            && player.distanceToSqr(hit) < REACH) {
                        if (message.action() == PlayerAction.ATTACK) {
                            connection.disconnect(player, hit);
                        } else {
                            interact(player, connection, featureType, message.feature(), hit);
                        }
                    }
                }));
    }

    private static void interact(
            final Player player,
            final Connection connection,
            final FeatureType featureType,
            final int featureId,
            final Vec3 hit) {
        for (final InteractionHand hand : InteractionHand.values()) {
            final ItemStack stack = player.getItemInHand(hand);
            final ItemStack oldStack = stack.copy();
            if (connection.interact(player, hit, featureType, featureId, stack, hand)) {
                updateItem(player, oldStack, stack, hand);
                break;
            }
        }
    }

    private static void updateItem(
            final Player player,
            final ItemStack oldStack,
            final ItemStack stack,
            final InteractionHand hand) {
        if (stack.getCount() <= 0 && !player.getAbilities().instabuild) {
            player.setItemInHand(hand, ItemStack.EMPTY);
        } else if (stack.getCount() < oldStack.getCount() && player.getAbilities().instabuild) {
            stack.setCount(oldStack.getCount());
        }
    }
}
