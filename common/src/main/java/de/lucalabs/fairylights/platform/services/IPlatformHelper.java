package de.lucalabs.fairylights.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import java.nio.file.Path;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;

public interface IPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given id is loaded.
     *
     * @param modId The mod to check if it is loaded.
     * @return True if the mod is loaded, false otherwise.
     */
    boolean isModLoaded(String modId);

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Gets the name of the environment type as a string.
     *
     * @return The name of the environment type.
     */
    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }

    /**
     * Creates and registers a new, static (non-synced, non-datapack) registry.
     *
     * @param key The key of the new registry.
     * @return The new registry.
     */
    <T> Registry<T> createRegistry(ResourceKey<Registry<T>> key);

    /**
     * Creates a new block entity type. The type still has to be registered.
     *
     * @param factory The constructor of the block entity.
     * @param blocks  The blocks the block entity can be attached to.
     * @return The new, unregistered block entity type.
     */
    <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks);

    Path getConfigDirectory();

    /** Sends a payload from the server to one player. */
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
}
