package de.lucalabs.fairylights.integrations.jei;

import de.lucalabs.fairylights.integrations.common.GenericRecipeLayout;
import de.lucalabs.fairylights.main.items.crafting.GenericIngredient;
import de.lucalabs.fairylights.main.items.crafting.GenericRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Stream;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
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
        final GenericRecipeLayout layout = this.layout(holder);
        focuses.getFocuses(VanillaTypes.ITEM_STACK).flatMap(focus -> {
            final ItemStack stack = focus.getTypedValue().getIngredient();
            GenericRecipeLayout.Input input = null;
            if (focus.getRole() == RecipeIngredientRole.INPUT) {
                input = layout.getInputsForIngredient(stack);
            } else if (focus.getRole() == RecipeIngredientRole.OUTPUT) {
                input = layout.getInputsForOutput(stack);
            }
            return Stream.ofNullable(input);
        }).findFirst().ifPresentOrElse(input -> {
            craftingGridHelper.createAndSetOutputs(builder, VanillaTypes.ITEM_STACK, layout.getOutput(input.inputs()));
            final List<IRecipeSlotBuilder> slots = craftingGridHelper.createAndSetInputs(builder, VanillaTypes.ITEM_STACK, input.inputs(), layout.getWidth(), layout.getHeight());
            for (int i = 0; i < 9; i++) {
                final GenericIngredient<?, ?> ingredient = input.ingredients()[i];
                if (ingredient == null) {
                    continue;
                }
                slots.get(i).addRichTooltipCallback((recipeSlotView, tooltip) -> {
                    if (recipeSlotView.getRole() == RecipeIngredientRole.INPUT) {
                        final List<Component> lines = new ArrayList<>();
                        ingredient.addTooltip(lines);
                        tooltip.addAll(lines);
                    }
                });
            }
        }, () -> {
            craftingGridHelper.createAndSetOutputs(builder, VanillaTypes.ITEM_STACK, layout.getOutputs());
            craftingGridHelper.createAndSetInputs(builder, VanillaTypes.ITEM_STACK, layout.getInputs(), layout.getWidth(), layout.getHeight());
        });
    }
}
