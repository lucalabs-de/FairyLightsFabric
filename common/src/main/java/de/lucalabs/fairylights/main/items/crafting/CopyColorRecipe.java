package de.lucalabs.fairylights.main.items.crafting;

import de.lucalabs.fairylights.main.items.DyeableItem;
import de.lucalabs.fairylights.main.util.Tags;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class CopyColorRecipe extends CustomRecipe {
    private static final int MIN_SLOTS = 2;

    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        int count = 0;
        for (int i = 0; i < input.size(); i++) {
            final ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && (!stack.is(Tags.DYEABLE) || count++ >= 2)) {
                return false;
            }
        }
        return input.width() * input.height() >= MIN_SLOTS;
    }

    @Override
    public ItemStack assemble(final CraftingInput input) {
        ItemStack original = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            final ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.is(Tags.DYEABLE)) {
                    if (original.isEmpty()) {
                        original = stack;
                    } else {
                        final ItemStack copy = stack.copy();
                        copy.setCount(1);
                        DyeableItem.setColor(copy, DyeableItem.getColor(original));
                        return copy;
                    }
                } else {
                    break;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        ItemStack original = ItemStack.EMPTY;
        final NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < remaining.size(); i++) {
            final ItemStack stack = input.getItem(i);
            final ItemStackTemplate remainder = stack.getItem().getCraftingRemainder();
            if (remainder != null) {
                remaining.set(i, remainder.create());
            } else if (original.isEmpty() && !stack.isEmpty() && stack.is(Tags.DYEABLE)) {
                final ItemStack rem = stack.copy();
                rem.setCount(1);
                remaining.set(i, rem);
                original = stack;
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<CopyColorRecipe> getSerializer() {
        return FairyLightCraftingRecipes.COPY_COLOR;
    }
}
