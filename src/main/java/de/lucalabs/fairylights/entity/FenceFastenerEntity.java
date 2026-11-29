package de.lucalabs.fairylights.entity;

import de.lucalabs.fairylights.blocks.FairyLightBlocks;
import de.lucalabs.fairylights.components.FairyLightComponents;
import de.lucalabs.fairylights.fastener.Fastener;
import de.lucalabs.fairylights.items.ConnectionItem;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.AABB;

public final class FenceFastenerEntity extends HangingEntity {
    private static final double HALF_SIZE = 3.0D / 16.0D;

    private static final EntityDataAccessor<Boolean> HIDDEN = SynchedEntityData.defineId(FenceFastenerEntity.class, EntityDataSerializers.BOOLEAN);

    private int surfaceCheckTime;

    public FenceFastenerEntity(final EntityType<? extends FenceFastenerEntity> type, final Level world) {
        super(type, world);
    }

    public FenceFastenerEntity(final Level world) {
        this(FairyLightEntities.FASTENER, world);
    }

    public FenceFastenerEntity(final Level world, final BlockPos pos) {
        this(world);
        this.setPos(pos.getX(), pos.getY(), pos.getZ());
    }

    public static FenceFastenerEntity create(final Level world, final BlockPos fence) {
        final FenceFastenerEntity fastener = new FenceFastenerEntity(world, fence);
        //fastener.forceSpawn = true;
        world.addFreshEntity(fastener);
        fastener.playPlacementSound();
        return fastener;
    }

    @Nullable
    public static FenceFastenerEntity find(final Level world, final BlockPos pos) {
        final BlockAttachedEntity entity = findHanging(world, pos);
        if (entity instanceof FenceFastenerEntity) {
            return (FenceFastenerEntity) entity;
        }
        return null;
    }

    @Nullable
    public static BlockAttachedEntity findHanging(final Level world, final BlockPos pos) {
        for (final BlockAttachedEntity e : world.getEntitiesOfClass(BlockAttachedEntity.class, new AABB(pos).inflate(2))) {
            if (e.getPos().equals(pos)) {
                return e;
            }
        }
        return null;
    }

    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HIDDEN, false);
    }

    public boolean isHidden() {
        return this.entityData.get(HIDDEN);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 4096;
    }

    @Override
    public boolean ignoreExplosion(final Explosion explosion) {
        return true;
    }

    @Override
    public boolean survives() {
        return !this.level().isLoaded(this.pos) || ConnectionItem.isFence(this.level().getBlockState(this.pos));
    }

    @Override
    public void remove(final RemovalReason reason) {
        this.getFastener().ifPresent(Fastener::remove);
        super.remove(reason);
    }

    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        }
        if (this.isAlive()) {
            this.markHurt();
            this.dropItem(level, source.getEntity());
            this.remove(RemovalReason.KILLED);
        }
        return true;
    }

    @Override
    public boolean canUsePortal(final boolean allowPassengers) {
        return false;
    }

    @Override
    public void dropItem(final ServerLevel level, @Nullable final Entity breaker) {
        this.getFastener().ifPresent(fastener -> fastener.dropItems(level, this.pos));
        if (breaker != null) {
            level.levelEvent(2001, this.pos, Block.getId(FairyLightBlocks.FASTENER.defaultBlockState()));
        }
    }

    @Override
    public void playPlacementSound() {
        final SoundType sound = FairyLightBlocks.FASTENER.defaultBlockState().getSoundType();
        this.playSound(sound.getPlaceSound(), (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.BLOCKS;
    }

    @Override
    public void setPos(final double x, final double y, final double z) {
        super.setPos(Mth.floor(x) + 0.5, Mth.floor(y) + 0.5, Mth.floor(z) + 0.5);
    }

    @Override
    protected void setDirection(final Direction facing) {
    }

    @Override
    protected AABB calculateBoundingBox(final BlockPos pos, final Direction direction) {
        final double x = pos.getX() + 0.5;
        final double y = pos.getY() + 0.5;
        final double z = pos.getZ() + 0.5;
        return new AABB(x - HALF_SIZE, y - HALF_SIZE, z - HALF_SIZE, x + HALF_SIZE, y + HALF_SIZE, z + HALF_SIZE);
    }

    @Override
    protected void recalculateBoundingBox() {
        this.setPosRaw(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5);
        this.setBoundingBox(this.calculateBoundingBox(this.pos, Direction.NORTH));
    }

    public Optional<AABB> getCullingBounds() {
        return this.getFastener().map(fastener -> fastener.getBounds().inflate(1));
    }

    @Override
    public void tick() {
        this.getFastener().ifPresent(fastener -> {
            if (this.level() instanceof ServerLevel level && (fastener.hasNoConnections() || this.checkSurface())) {
                this.dropItem(level, null);
                this.remove(RemovalReason.DISCARDED);
            } else if (fastener.update() && !this.level().isClientSide()) {
                FairyLightComponents.FASTENER.sync(this);
            }
        });
    }

    private boolean checkSurface() {
        if (this.surfaceCheckTime++ == 100) {
            this.surfaceCheckTime = 0;
            return !this.survives();
        }
        return false;
    }

    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 hit) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof ConnectionItem) {
            if (this.level().isClientSide()) {
                player.swing(hand);
            } else {
                this.getFastener().ifPresent(fastener -> ((ConnectionItem) stack.getItem()).connect(stack, player, this.level(), fastener));
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.STICK)) {
            if (this.level().isClientSide()) {
                player.swing(hand);
            } else {
                this.entityData.set(HIDDEN, !this.isHidden());
            }
            return InteractionResult.SUCCESS;
        }
        return super.interact(player, hand, hit);
    }

    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("pos", BlockPos.CODEC, this.pos);
        output.putBoolean("hidden", this.isHidden());
    }

    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.pos = input.read("pos", BlockPos.CODEC).orElse(this.pos);
        this.entityData.set(HIDDEN, input.getBooleanOr("hidden", false));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    private Optional<Fastener<?>> getFastener() {
        return FairyLightComponents.FASTENER.get(this).get();
    }
}
