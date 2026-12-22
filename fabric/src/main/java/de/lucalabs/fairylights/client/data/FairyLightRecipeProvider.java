package de.lucalabs.fairylights.client.data;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.main.items.crafting.FairyLightCraftingRecipes;
import de.lucalabs.fairylights.main.util.Tags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class FairyLightRecipeProvider extends FabricRecipeProvider {
    public FairyLightRecipeProvider(final FabricPackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(
            final HolderLookup.Provider registries,
            final BootstrapContext<Recipe<?>> recipeOutput,
            final BootstrapContext<Advancement> advancementOutput) {
        return new Recipes(recipeOutput, advancementOutput);
    }

    @Override
    public String getName() {
        return "Fairy Lights Recipes";
    }

    private static final class Recipes extends RecipeProvider {
        Recipes(final BootstrapContext<Recipe<?>> recipeOutput, final BootstrapContext<Advancement> advancementOutput) {
            super(recipeOutput, advancementOutput);
        }

        @Override
        public void buildRecipes() {
            this.shaped(RecipeCategory.DECORATIONS, FairyLightItems.INCANDESCENT_LIGHT, 4)
                    .pattern(" I ")
                    .pattern("ITI")
                    .pattern(" G ")
                    .define('I', Items.IRON_NUGGET)
                    .define('G', Items.GLASS_PANE)
                    .define('T', Items.TORCH)
                    .unlockedBy("has_iron", has(Items.IRON_NUGGET))
                    .unlockedBy("has_torch", has(Items.TORCH))
                    .save(this.output);

            this.shaped(RecipeCategory.DECORATIONS, FairyLightItems.OIL_LANTERN, 4)
                    .pattern(" I ")
                    .pattern("STS")
                    .pattern("IGI")
                    .define('I', Items.IRON_NUGGET)
                    .define('G', Items.GLASS_PANE)
                    .define('T', Items.TORCH)
                    .define('S', Items.STICK)
                    .unlockedBy("has_iron", has(Items.IRON_NUGGET))
                    .unlockedBy("has_torch", has(Items.TORCH))
                    .save(this.output);

            this.shaped(RecipeCategory.DECORATIONS, FairyLightItems.CANDLE_LANTERN, 4)
                    .pattern(" I ")
                    .pattern("GTG")
                    .pattern("IGI")
                    .define('I', Items.IRON_NUGGET)
                    .define('G', Items.GOLD_NUGGET)
                    .define('T', Items.TORCH)
                    .unlockedBy("has_iron", has(Items.IRON_NUGGET))
                    .unlockedBy("has_torch", has(Items.TORCH))
                    .save(this.output);

            this.shaped(RecipeCategory.DECORATIONS, FairyLightItems.GARLAND, 2)
                    .pattern("I-I")
                    .define('I', Items.IRON_NUGGET)
                    .define('-', Items.VINE)
                    .unlockedBy("has_iron", has(Items.IRON_NUGGET))
                    .unlockedBy("has_vine", has(Items.VINE))
                    .save(this.output);

            this.shaped(RecipeCategory.DECORATIONS, FairyLightItems.LETTER_BUNTING)
                    .pattern("I-I")
                    .pattern("PBF")
                    .define('I', Items.IRON_NUGGET)
                    .define('-', Items.STRING)
                    .define('P', Items.PAPER)
                    .define('B', Items.INK_SAC)
                    .define('F', Items.FEATHER)
                    .unlockedBy("has_iron", has(Items.IRON_NUGGET))
                    .unlockedBy("has_string", has(Items.STRING))
                    .save(this.output);

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.HANGING_LIGHTS)
                    .unlockedBy("has_lights", has(Tags.LIGHTS))
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "hanging_lights"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.HANGING_LIGHTS_AUGMENTATION)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "hanging_lights_augmentation"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.PENNANT_BUNTING)
                    .unlockedBy("has_pennants", has(Tags.PENNANTS))
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pennant_bunting"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.TINSEL_GARLAND)
                    .unlockedBy("has_iron", has(Items.IRON_NUGGET))
                    .unlockedBy("has_string", has(Items.STRING))
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "tinsel_garland"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.PENNANT_BUNTING_AUGMENTATION)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pennant_bunting_augmentation"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.EDIT_COLOR)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "edit_color"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.COPY_COLOR)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "copy_color"));

            this.pennantRecipe(FairyLightCraftingRecipes.TRIANGLE_PENNANT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "triangle_pennant"));

            this.pennantRecipe(FairyLightCraftingRecipes.SPEARHEAD_PENNANT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "spearhead_pennant"));

            this.pennantRecipe(FairyLightCraftingRecipes.SWALLOWTAIL_PENNANT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "swallowtail_pennant"));

            this.pennantRecipe(FairyLightCraftingRecipes.SQUARE_PENNANT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "square_pennant"));

            this.lightRecipe(FairyLightCraftingRecipes.FAIRY_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "fairy_light"));
            this.lightRecipe(FairyLightCraftingRecipes.PAPER_LANTERN)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "paper_lantern"));
            this.lightRecipe(FairyLightCraftingRecipes.ORB_LANTERN)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "orb_lantern"));
            this.lightRecipe(FairyLightCraftingRecipes.FLOWER_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "flower_light"));
            this.lightRecipe(FairyLightCraftingRecipes.CANDLE_LANTERN_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "candle_lantern_light"));
            this.lightRecipe(FairyLightCraftingRecipes.OIL_LANTERN_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "oil_lantern_light"));
            this.lightRecipe(FairyLightCraftingRecipes.JACK_O_LANTERN)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "jack_o_lantern"));
            this.lightRecipe(FairyLightCraftingRecipes.SKULL_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "skull_light"));
            this.lightRecipe(FairyLightCraftingRecipes.GHOST_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "ghost_light"));
            this.lightRecipe(FairyLightCraftingRecipes.SPIDER_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "spider_light"));
            this.lightRecipe(FairyLightCraftingRecipes.WITCH_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "witch_light"));
            this.lightRecipe(FairyLightCraftingRecipes.SNOWFLAKE_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "snowflake_light"));
            this.lightRecipe(FairyLightCraftingRecipes.HEART_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "heart_light"));
            this.lightRecipe(FairyLightCraftingRecipes.MOON_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "moon_light"));
            this.lightRecipe(FairyLightCraftingRecipes.STAR_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "star_light"));
            this.lightRecipe(FairyLightCraftingRecipes.ICICLE_LIGHTS)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "icicle_lights"));
            this.lightRecipe(FairyLightCraftingRecipes.METEOR_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "meteor_light"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.LIGHT_TWINKLE)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "light_twinkle"));

            GenericRecipeBuilder.customRecipe(FairyLightCraftingRecipes.COLOR_CHANGING_LIGHT)
                    .build(this.output, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "color_changing_light"));
        }

        private GenericRecipeBuilder lightRecipe(final RecipeSerializer<?> serializer) {
            return GenericRecipeBuilder.customRecipe(serializer)
                    .unlockedBy("has_iron", has(Items.IRON_NUGGET))
                    .unlockedBy("has_dye", has(Tags.DYES));
        }

        private GenericRecipeBuilder pennantRecipe(final RecipeSerializer<?> serializer) {
            return GenericRecipeBuilder.customRecipe(serializer)
                    .unlockedBy("has_paper", has(Items.PAPER))
                    .unlockedBy("has_string", has(Items.STRING));
        }
    }
}
