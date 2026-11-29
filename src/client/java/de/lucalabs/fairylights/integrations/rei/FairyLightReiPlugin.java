package de.lucalabs.fairylights.integrations.rei;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import de.lucalabs.fairylights.FairyLights;
import de.lucalabs.fairylights.integrations.jei.GenericRecipeLayout;
import de.lucalabs.fairylights.items.crafting.GenericRecipe;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCustomDisplay;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;

public class FairyLightReiPlugin implements REIClientPlugin {
    @Override
    public void registerDisplays(final DisplayRegistry registry) {
        BuiltInRegistries.RECIPE_SERIALIZER.entrySet().forEach(entry -> {
            final Identifier id = entry.getKey().identifier();
            if (!FairyLights.ID.equals(id.getNamespace())) {
                return;
            }
            final Recipe<?> recipe = entry.getValue().codec().codec().parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow();
            if (recipe instanceof final GenericRecipe generic && generic.isSpecial()) {
                final GenericRecipeLayout layout = new GenericRecipeLayout(generic);
                final List<EntryIngredient> inputs = layout.getInputs().stream().map(EntryIngredients::ofItemStacks).toList();
                final List<EntryIngredient> outputs = List.of(EntryIngredients.ofItemStacks(layout.getOutputs()));
                registry.add(new DefaultCustomDisplay(inputs, outputs, Optional.of(id)));
            }
        });
    }
}
