package de.lucalabs.fairylights.platform;

import net.neoforged.fml.loading.FMLPaths;
import java.nio.file.Path;
import de.lucalabs.fairylights.platform.services.IPlatformHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class NeoForgePlatformHelper implements IPlatformHelper {

    /**
     * Registries created by the common code. NeoForge only accepts new registries during {@link NewRegistryEvent},
     * see {@link #registerCreatedRegistries(NewRegistryEvent)}.
     */
    private static final List<Registry<?>> CREATED_REGISTRIES = new ArrayList<>();

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(final String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.isProduction();
    }

    @Override
    public <T> Registry<T> createRegistry(final ResourceKey<Registry<T>> key) {
        final Registry<T> registry = new RegistryBuilder<>(key).create();
        CREATED_REGISTRIES.add(registry);
        return registry;
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(final BiFunction<BlockPos, BlockState, T> factory, final Block... blocks) {
        return new BlockEntityType<>(factory::apply, blocks);
    }

    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendToPlayer(final ServerPlayer player, final CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void registerCreatedRegistries(final NewRegistryEvent event) {
        CREATED_REGISTRIES.forEach(event::register);
    }
}
