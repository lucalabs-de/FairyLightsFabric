package de.lucalabs.fairylights.integrations.jei;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.main.items.crafting.GenericRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class FairyLightJeiPlugin implements IModPlugin {

    @Override
    public @NotNull Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, "plugin");
    }

    @Override
    public void registerVanillaCategoryExtensions(final IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(GenericRecipe.class, new GenericRecipeWrapper());
    }

    @Override
    public void registerRecipes(final IRecipeRegistration registration) {
        final List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        BuiltInRegistries.RECIPE_SERIALIZER.entrySet().forEach(entry -> {
            final Identifier id = entry.getKey().identifier();
            if (!Constants.MOD_ID.equals(id.getNamespace())) {
                return;
            }
            final Recipe<?> recipe = entry.getValue().codec().codec().parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow();
            if (recipe instanceof final GenericRecipe generic) {
                recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), generic));
            }
        });
        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
    }

    @Override
    public void registerItemSubtypes(final ISubtypeRegistration registry) {
        final ColorSubtypeInterpreter interpreter = new ColorSubtypeInterpreter();
        registry.registerSubtypeInterpreter(FairyLightItems.TRIANGLE_PENNANT, interpreter);
        registry.registerSubtypeInterpreter(FairyLightItems.SPEARHEAD_PENNANT, interpreter);
        registry.registerSubtypeInterpreter(FairyLightItems.SWALLOWTAIL_PENNANT, interpreter);
        registry.registerSubtypeInterpreter(FairyLightItems.SQUARE_PENNANT, interpreter);
        FairyLightItems.lights().forEach(i -> registry.registerSubtypeInterpreter(i, interpreter));
    }
}
