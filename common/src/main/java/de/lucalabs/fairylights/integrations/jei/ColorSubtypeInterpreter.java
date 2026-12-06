package de.lucalabs.fairylights.integrations.jei;

import de.lucalabs.fairylights.main.util.StackData;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ColorSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
    @Override
    public @Nullable Object getSubtypeData(final ItemStack stack, final UidContext context) {
        final CompoundTag compound = StackData.get(stack);
        if (compound != null && compound.contains("color")) {
            return compound.getIntOr("color", 0);
        }
        return null;
    }
}
