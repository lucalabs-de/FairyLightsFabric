package de.lucalabs.fairylights.data;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import de.lucalabs.fairylights.FairyLights;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeSerializer;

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
        final var recipe = this.serializer.codec().codec().parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow();
        if (this.criteria.isEmpty()) {
            output.accept(key, recipe, null);
            return;
        }
        final var advancement = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(key))
                .rewards(AdvancementRewards.Builder.recipe(key))
                .requirements(AdvancementRequirements.Strategy.OR);
        this.criteria.forEach(advancement::addCriterion);
        output.accept(key, recipe, advancement.build(Identifier.fromNamespaceAndPath(id.getNamespace(), "recipes/" + FairyLights.ID + "/" + id.getPath())));
    }
}
