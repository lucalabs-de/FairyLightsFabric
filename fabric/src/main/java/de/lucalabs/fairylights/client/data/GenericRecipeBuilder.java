package de.lucalabs.fairylights.client.data;

import de.lucalabs.fairylights.Constants;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class GenericRecipeBuilder {
    private final RecipeSerializer<?> serializer;

    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    public GenericRecipeBuilder(final RecipeSerializer<?> serializer) {
        this.serializer = Objects.requireNonNull(serializer, "serializer");
    }

    public static GenericRecipeBuilder customRecipe(final RecipeSerializer<?> serializer) {
        return new GenericRecipeBuilder(serializer);
    }

    public GenericRecipeBuilder unlockedBy(final String name, final Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void build(final RecipeOutput output, final Identifier id) {
        final ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> key = ResourceKey.create(Registries.RECIPE, id);
        final var recipe = new SerializedOnly(this.serializer);
        if (this.criteria.isEmpty()) {
            output.accept(key, recipe, null);
            return;
        }
        final var advancement = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(output.lookup(Registries.RECIPE).getOrThrow(key)))
                .rewards(AdvancementRewards.Builder.recipe(key))
                .requirements(AdvancementRequirements.Strategy.OR);
        this.criteria.forEach(advancement::addCriterion);
        output.accept(key, recipe, advancement.build(Identifier.fromNamespaceAndPath(id.getNamespace(), "recipes/" + Constants.MOD_ID + "/" + id.getPath())));
    }

    @SuppressWarnings("unchecked")
    private record SerializedOnly(RecipeSerializer<?> serializer) implements Recipe<CraftingInput> {
        @Override
        public boolean matches(final CraftingInput input, final Level level) {
            return false;
        }

        @Override
        public ItemStack assemble(final CraftingInput input) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean showNotification() {
            return false;
        }

        @Override
        public String group() {
            return "";
        }

        @Override
        public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
            return (RecipeSerializer<? extends Recipe<CraftingInput>>) this.serializer;
        }

        @Override
        public RecipeType<? extends Recipe<CraftingInput>> getType() {
            return RecipeType.CRAFTING;
        }

        @Override
        public PlacementInfo placementInfo() {
            return PlacementInfo.NOT_PLACEABLE;
        }

        @Override
        public RecipeBookCategory recipeBookCategory() {
            return RecipeBookCategories.CRAFTING_MISC;
        }
    }
}
