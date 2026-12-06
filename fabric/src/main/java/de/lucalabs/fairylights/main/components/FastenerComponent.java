package de.lucalabs.fairylights.main.components;

import de.lucalabs.fairylights.main.fastener.Fastener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

public final class FastenerComponent extends GenericComponent<Fastener<?>> implements AutoSyncedComponent {

    private static final String DATA_KEY = "fastener";

    @Override
    public void readData(ValueInput input) {
        if (delegate != null) {
            input.read(DATA_KEY, CompoundTag.CODEC).ifPresent(delegate::readFromNbt);
        }
    }

    @Override
    public void writeData(ValueOutput output) {
        if (delegate != null) {
            final CompoundTag tag = new CompoundTag();
            delegate.writeToNbt(tag);
            output.store(DATA_KEY, CompoundTag.CODEC, tag);
        }
    }

    public FastenerComponent setFastener(Fastener<?> fastener) {
        return (FastenerComponent) super.set(fastener);
    }
}
