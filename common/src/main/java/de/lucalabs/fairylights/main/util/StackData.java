package de.lucalabs.fairylights.main.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public final class StackData {
    private StackData() {
    }

    @Nullable
    public static CompoundTag get(final ItemStack stack) {
        final CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    public static CompoundTag getOrEmpty(final ItemStack stack) {
        final CompoundTag tag = get(stack);
        return tag == null ? new CompoundTag() : tag;
    }

    public static void set(final ItemStack stack, @Nullable final CompoundTag tag) {
        if (tag == null) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }

    public static void update(final ItemStack stack, final Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
    }

    public static ItemStack readStack(final Tag tag) {
        return ItemStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(ItemStack.EMPTY);
    }

    public static Tag writeStack(final ItemStack stack) {
        return ItemStack.OPTIONAL_CODEC.encodeStart(NbtOps.INSTANCE, stack).getOrThrow();
    }

    public static boolean has(final ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }
}
