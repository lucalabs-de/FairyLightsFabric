package de.lucalabs.fairylights.integrations.jei;

import de.lucalabs.fairylights.items.crafting.GenericRecipe;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public final class GenericRecipeWrapper implements ICraftingCategoryExtension<GenericRecipe> {
    private final Map<GenericRecipe, GenericRecipeLayout> layouts = new WeakHashMap<>();

    private GenericRecipeLayout layout(final RecipeHolder<GenericRecipe> holder) {
        return this.layouts.computeIfAbsent(holder.value(), GenericRecipeLayout::new);
    }

    @Override
    public List<SlotDisplay> getIngredients(final RecipeHolder<GenericRecipe> holder) {
        return List.of();
    }

    @Override
    public int getWidth(final RecipeHolder<GenericRecipe> holder) {
        return this.layout(holder).getWidth();
    }

    @Override
    public int getHeight(final RecipeHolder<GenericRecipe> holder) {
        return this.layout(holder).getHeight();
    }

    @Override
    public void setRecipe(final RecipeHolder<GenericRecipe> holder, final IRecipeLayoutBuilder builder, final ICraftingGridHelper craftingGridHelper, final IFocusGroup focuses) {
        this.layout(holder).setRecipe(builder, craftingGridHelper, focuses);
    }
}
