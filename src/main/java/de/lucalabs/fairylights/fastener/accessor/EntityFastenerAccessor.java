package de.lucalabs.fairylights.fastener.accessor;

import de.lucalabs.fairylights.components.FairyLightComponents;
import de.lucalabs.fairylights.components.GenericComponent;
import de.lucalabs.fairylights.fastener.EntityFastener;
import de.lucalabs.fairylights.fastener.Fastener;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class EntityFastenerAccessor<E extends Entity> implements FastenerAccessor {
    private final Class<? extends E> entityClass;

    private UUID uuid;

    @Nullable
    private E entity;

    @Nullable
    private Vec3 pos;

    public EntityFastenerAccessor(final Class<? extends E> entityClass) {
        this(entityClass, (UUID) null);
    }

    public EntityFastenerAccessor(final Class<? extends E> entityClass, final EntityFastener<E> fastener) {
        this(entityClass, fastener.getEntity().getUUID());
        this.entity = fastener.getEntity();
        this.pos = this.entity.position();
    }

    public EntityFastenerAccessor(final Class<? extends E> entityClass, final UUID uuid) {
        this.entityClass = entityClass;
        this.uuid = uuid;
    }

    @Override
    public Optional<Fastener<?>> get(final Level world, final boolean load) {
        if (this.entity == null) {
            if (world instanceof ServerLevel) {
                final Entity e = ((ServerLevel) world).getEntity(this.uuid);
                if (this.entityClass.isInstance(e)) {
                    this.entity = this.entityClass.cast(e);
                }
            } else if (this.pos != null) {
                List<? extends E> relevantEntities = world.getEntitiesOfClass(
                        this.entityClass,
                        new AABB(this.pos.subtract(1.0D, 1.0D, 1.0D),
                                this.pos.add(1.0D, 1.0D, 1.0D)));

                for (final E entity : relevantEntities) {
                    if (this.uuid.equals(entity.getUUID())) {
                        this.entity = entity;
                        break;
                    }
                }
            }
        }

        if (this.entity != null && this.entity.level() == world) {
            this.pos = this.entity.position();
            return FairyLightComponents.FASTENER.maybeGet(entity).flatMap(GenericComponent::get);
        }

        return Optional.empty();
    }

    @Override
    public boolean isGone(final Level world) {
        return !world.isClientSide()
                && this.entity != null
                && (FairyLightComponents.FASTENER.get(this.entity).get().isEmpty() || this.entity.level() != world);
    }

    @Override
    public boolean equals(@Nullable final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof EntityFastenerAccessor<?>) {
            return this.uuid.equals(((EntityFastenerAccessor<?>) obj).uuid);
        }
        return false;
    }

    @Override
    public CompoundTag serialize() {
        final CompoundTag tag = new CompoundTag();
        tag.store("UUID", UUIDUtil.CODEC, this.uuid);
        if (this.pos != null) {
            final ListTag pos = new ListTag();
            pos.add(DoubleTag.valueOf(this.pos.x));
            pos.add(DoubleTag.valueOf(this.pos.y));
            pos.add(DoubleTag.valueOf(this.pos.z));
            tag.put("Pos", pos);
        }
        return tag;
    }

    @Override
    public void deserialize(final CompoundTag tag) {
        this.uuid = tag.read("UUID", UUIDUtil.CODEC).orElseThrow();
        if (tag.contains("Pos")) {
            final ListTag pos = tag.getListOrEmpty("Pos");
            this.pos = new Vec3(pos.getDoubleOr(0, 0.0D), pos.getDoubleOr(1, 0.0D), pos.getDoubleOr(2, 0.0D));
        } else {
            this.pos = null;
        }
        this.entity = null;
    }
}
