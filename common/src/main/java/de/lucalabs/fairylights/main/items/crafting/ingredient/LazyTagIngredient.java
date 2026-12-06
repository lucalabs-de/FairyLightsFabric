package de.lucalabs.fairylights.main.items.crafting.ingredient;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

public final class LazyTagIngredient {
    private LazyTagIngredient() {}

    public static Ingredient of(final TagKey<Item> tag) {
        return Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(tag));
    }
}
