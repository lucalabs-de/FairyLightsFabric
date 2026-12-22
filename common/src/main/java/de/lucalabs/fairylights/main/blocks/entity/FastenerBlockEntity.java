package de.lucalabs.fairylights.main.blocks.entity;

import net.minecraft.server.level.ServerLevel;
import de.lucalabs.fairylights.main.jingle.Jingles;
import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.blocks.FairyLightBlocks;
import de.lucalabs.fairylights.main.blocks.FastenerBlock;
import de.lucalabs.fairylights.platform.Services;
import de.lucalabs.fairylights.main.fastener.Fastener;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class FastenerBlockEntity extends BlockEntity {
    public FastenerBlockEntity(final BlockPos pos, final BlockState state) {
        super(FairyLightBlockEntities.FASTENER, pos, state);
    }

    // TODO check if this is ever needed
//    @Override
//    public Box getRenderBoundingBox() {
//        return this.getFastener().map(fastener -> fastener.getBounds().expand(1)).orElseGet(() -> ForgeRendering.getRenderBoundingBox(this));
//    }

    public static void tick(Level world, BlockPos pos, BlockState state, FastenerBlockEntity be) {
        be.getFastener().ifPresent(fastener -> {
            if (world instanceof final ServerLevel level) {
                Jingles.offer(level, fastener);
            }
            if (!world.isClientSide() && fastener.hasNoConnections()) {
                world.removeBlock(pos, false);
            } else if (!world.isClientSide() && fastener.update()) {
                be.setChanged();
                world.sendBlockUpdated(pos, state, state, 3);
            }
        });
    }

    public static void tickClient(Level level, BlockPos pos, BlockState state, FastenerBlockEntity be) {
        be.getFastener().ifPresent(Fastener::update);
    }

    public Vec3 getOffset() {
        return FairyLightBlocks.FASTENER.getOffset(this.getFacing(), 0.125F);
    }

    public Direction getFacing() {
        final BlockState state = this.level.getBlockState(this.worldPosition);
        if (state.getBlock() != FairyLightBlocks.FASTENER) {
            return Direction.UP;
        }
        return state.getValue(FastenerBlock.FACING);
    }

    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        super.preRemoveSideEffects(pos, state);
        final Level world = this.level;
        this.getFastener().ifPresent(f -> {
            f.remove();
            f.dropItems(world, pos);
        });
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void setLevel(final Level world) {
        super.setLevel(world);
        this.getFastener().ifPresent(fastener -> fastener.setWorld(world));
    }

    public Optional<Fastener<?>> getFastener() {
        return Services.COMPONENTS.maybeGet(this, Services.KEYS.FASTENER());
    }
}
