package de.lucalabs.fairylights.main.items.crafting;

import de.lucalabs.fairylights.main.util.StackData;
import com.google.common.collect.ImmutableList;
import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.items.DyeableItem;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.main.items.HangingLightsConnectionItem;
import de.lucalabs.fairylights.main.items.crafting.ingredient.BasicAuxiliaryIngredient;
import de.lucalabs.fairylights.main.items.crafting.ingredient.BasicRegularIngredient;
import de.lucalabs.fairylights.main.items.crafting.ingredient.InertBasicAuxiliaryIngredient;
import de.lucalabs.fairylights.main.items.crafting.ingredient.LazyTagIngredient;
import de.lucalabs.fairylights.main.string.StringTypes;
import de.lucalabs.fairylights.main.util.Blender;
import de.lucalabs.fairylights.main.util.OreDictUtils;
import de.lucalabs.fairylights.main.util.Tags;
import de.lucalabs.fairylights.main.util.Utils;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.Recipe;

public final class FairyLightCraftingRecipes {

    public static final RecipeSerializer<GenericRecipe> HANGING_LIGHTS = register(
            "crafting_special_hanging_lights",
            () -> lazySerializer(FairyLightCraftingRecipes::createHangingLights));

    public static final RecipeSerializer<GenericRecipe> HANGING_LIGHTS_AUGMENTATION = register(
            "crafting_special_hanging_lights_augmentation",
            () -> lazySerializer(FairyLightCraftingRecipes::createHangingLightsAugmentation));

    public static final RecipeSerializer<GenericRecipe> PENNANT_BUNTING = register(
            "crafting_special_pennant_bunting",
            () -> lazySerializer(FairyLightCraftingRecipes::createPennantBunting));

    public static final RecipeSerializer<GenericRecipe> PENNANT_BUNTING_AUGMENTATION = register(
            "crafting_special_pennant_bunting_augmentation",
            () -> lazySerializer(FairyLightCraftingRecipes::createPennantBuntingAugmentation));

    public static final RecipeSerializer<GenericRecipe> TINSEL_GARLAND = register(
            "crafting_special_tinsel_garland",
            () -> lazySerializer(FairyLightCraftingRecipes::createTinselGarland));

    public static final RecipeSerializer<GenericRecipe> TRIANGLE_PENNANT = register(
            "crafting_special_triangle_pennant",
            () -> lazySerializer(FairyLightCraftingRecipes::createTrianglePennant));

    public static final RecipeSerializer<GenericRecipe> SPEARHEAD_PENNANT = register(
            "crafting_special_spearhead_pennant",
            () -> lazySerializer(FairyLightCraftingRecipes::createSpearheadPennant));

    public static final RecipeSerializer<GenericRecipe> SWALLOWTAIL_PENNANT = register(
            "crafting_special_swallowtail_pennant",
            () -> lazySerializer(FairyLightCraftingRecipes::createSwallowtailPennant));

    public static final RecipeSerializer<GenericRecipe> SQUARE_PENNANT = register(
            "crafting_special_square_pennant",
            () -> lazySerializer(FairyLightCraftingRecipes::createSquarePennant));

    public static final RecipeSerializer<GenericRecipe> FAIRY_LIGHT = register(
            "crafting_special_fairy_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createFairyLight));

    public static final RecipeSerializer<GenericRecipe> PAPER_LANTERN = register(
            "crafting_special_paper_lantern",
            () -> lazySerializer(FairyLightCraftingRecipes::createPaperLantern));

    public static final RecipeSerializer<GenericRecipe> ORB_LANTERN = register(
            "crafting_special_orb_lantern",
            () -> lazySerializer(FairyLightCraftingRecipes::createOrbLantern));

    public static final RecipeSerializer<GenericRecipe> FLOWER_LIGHT = register(
            "crafting_special_flower_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createFlowerLight));

    public static final RecipeSerializer<GenericRecipe> CANDLE_LANTERN_LIGHT = register(
            "crafting_special_candle_lantern_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createCandleLanternLight));

    public static final RecipeSerializer<GenericRecipe> OIL_LANTERN_LIGHT = register(
            "crafting_special_oil_lantern_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createOilLanternLight));

    public static final RecipeSerializer<GenericRecipe> JACK_O_LANTERN = register(
            "crafting_special_jack_o_lantern",
            () -> lazySerializer(FairyLightCraftingRecipes::createJackOLantern));

    public static final RecipeSerializer<GenericRecipe> SKULL_LIGHT = register(
            "crafting_special_skull_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createSkullLight));

    public static final RecipeSerializer<GenericRecipe> GHOST_LIGHT = register(
            "crafting_special_ghost_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createGhostLight));

    public static final RecipeSerializer<GenericRecipe> SPIDER_LIGHT = register(
            "crafting_special_spider_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createSpiderLight));

    public static final RecipeSerializer<GenericRecipe> WITCH_LIGHT = register(
            "crafting_special_witch_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createWitchLight));

    public static final RecipeSerializer<GenericRecipe> SNOWFLAKE_LIGHT = register(
            "crafting_special_snowflake_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createSnowflakeLight));

    public static final RecipeSerializer<GenericRecipe> HEART_LIGHT = register(
            "crafting_special_heart_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createHeartLight));

    public static final RecipeSerializer<GenericRecipe> MOON_LIGHT = register(
            "crafting_special_moon_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createMoonLight));

    public static final RecipeSerializer<GenericRecipe> STAR_LIGHT = register(
            "crafting_special_star_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createStarLight));

    public static final RecipeSerializer<GenericRecipe> ICICLE_LIGHTS = register(
            "crafting_special_icicle_lights",
            () -> lazySerializer(FairyLightCraftingRecipes::createIcicleLights));

    public static final RecipeSerializer<GenericRecipe> METEOR_LIGHT = register(
            "crafting_special_meteor_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createMeteorLight));

    public static final RecipeSerializer<GenericRecipe> LIGHT_TWINKLE = register(
            "crafting_special_light_twinkle",
            () -> lazySerializer(FairyLightCraftingRecipes::createLightTwinkle));

    public static final RecipeSerializer<GenericRecipe> COLOR_CHANGING_LIGHT = register(
            "crafting_special_color_changing_light",
            () -> lazySerializer(FairyLightCraftingRecipes::createColorChangingLight));

    public static final RecipeSerializer<GenericRecipe> EDIT_COLOR = register(
            "crafting_special_edit_color",
            () -> lazySerializer(FairyLightCraftingRecipes::createDyeColor));

    public static final RecipeSerializer<CopyColorRecipe> COPY_COLOR = register(
            "crafting_special_copy_color",
            () -> serializer(CopyColorRecipe::new));

    private static RegularIngredient dyeSubtypeIngredient() {
        return new BasicRegularIngredient(LazyTagIngredient.of(Tags.DYES)) {
            @Override
            public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
                return DyeableItem.getDyeColor(output).map(dye -> ImmutableList.of(OreDictUtils.getDyes(dye))).orElse(ImmutableList.of());
            }

            @Override
            public boolean dictatesOutputType() {
                return true;
            }

            @Override
            public void matched(final ItemStack ingredient, final CompoundTag nbt) {
                DyeableItem.setColor(nbt, OreDictUtils.getDyeColor(ingredient));
            }
        };
    }

    private FairyLightCraftingRecipes() {}


    private static GenericRecipe createDyeColor() {
        return new GenericRecipeBuilder(() -> EDIT_COLOR)
                .withShape("I")
                .withIngredient('I', Tags.DYEABLE).withOutput('I')
                .withAuxiliaryIngredient(new BasicAuxiliaryIngredient<Blender>(LazyTagIngredient.of(Tags.DYES), true, 8) {
                    @Override
                    public Blender accumulator() {
                        return new Blender();
                    }

                    @Override
                    public void consume(final Blender data, final ItemStack ingredient) {
                        data.add(DyeableItem.getColor(OreDictUtils.getDyeColor(ingredient)));
                    }

                    @Override
                    public boolean finish(final Blender data, final CompoundTag nbt) {
                        DyeableItem.setColor(nbt, data.blend());
                        return false;
                    }
                })
                .build();
    }

    private static GenericRecipe createLightTwinkle() {
        return new GenericRecipeBuilder(() -> LIGHT_TWINKLE)
                .withShape("L")
                .withIngredient('L', Tags.TWINKLING_LIGHTS).withOutput('L')
                .withAuxiliaryIngredient(new InertBasicAuxiliaryIngredient(Ingredient.of(Items.GLOWSTONE_DUST), true, 1) {
                    @Override
                    public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
                        return useInputsForTagBool(output, "twinkle", true) ? super.getInput(output) : ImmutableList.of();
                    }

                    @Override
                    public void present(final CompoundTag nbt) {
                        nbt.putBoolean("twinkle", true);
                    }

                    @Override
                    public void absent(final CompoundTag nbt) {
                        nbt.putBoolean("twinkle", false);
                    }

                    @Override
                    public void addTooltip(final List<Component> tooltip) {
                        super.addTooltip(tooltip);
                        tooltip.add(Utils.formatRecipeTooltip("recipe.fairylights.twinkling_lights.glowstone"));
                    }
                })
                .build();
    }

    private static GenericRecipe createColorChangingLight() {
        return new GenericRecipeBuilder(() -> COLOR_CHANGING_LIGHT)
                .withShape("IG")
                .withIngredient('I', Tags.DYEABLE_LIGHTS).withOutput('I')
                .withIngredient('G', Items.GOLD_NUGGET)
                .withAuxiliaryIngredient(new BasicAuxiliaryIngredient<ListTag>(LazyTagIngredient.of(Tags.DYES), true, 8) {
                    @Override
                    public ListTag accumulator() {
                        return new ListTag();
                    }

                    @Override
                    public void consume(final ListTag data, final ItemStack ingredient) {
                        data.add(IntTag.valueOf(DyeableItem.getColor(OreDictUtils.getDyeColor(ingredient))));
                    }

                    @Override
                    public boolean finish(final ListTag data, final CompoundTag nbt) {
                        if (!data.isEmpty()) {
                            if (nbt.contains("color")) {
                                data.add(0, IntTag.valueOf(nbt.getIntOr("color", 0)));
                                nbt.remove("color");
                            }
                            nbt.put("colors", data);
                        }
                        return false;
                    }
                })
                .build();
    }

    private static GenericRecipe createHangingLights() {
        return new GenericRecipeBuilder(() -> HANGING_LIGHTS, FairyLightItems.HANGING_LIGHTS)
                .withShape("I-I")
                .withIngredient('I', Items.IRON_NUGGET)
                .withIngredient('-', Items.STRING)
                .withAuxiliaryIngredient(new LightIngredient(true))
                .withAuxiliaryIngredient(new InertBasicAuxiliaryIngredient(LazyTagIngredient.of(Tags.DYES_WHITE), false, 1) {
                    @Override
                    public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
                        final CompoundTag tag = StackData.get(output);
                        return tag != null && HangingLightsConnectionItem.getString(tag) == StringTypes.WHITE_STRING ? super.getInput(output) : ImmutableList.of();
                    }

                    @Override
                    public void present(final CompoundTag nbt) {
                        HangingLightsConnectionItem.setString(nbt, StringTypes.WHITE_STRING);
                    }

                    @Override
                    public void absent(final CompoundTag nbt) {
                        HangingLightsConnectionItem.setString(nbt, StringTypes.BLACK_STRING);
                    }

                    @Override
                    public void addTooltip(final List<Component> tooltip) {
                        super.addTooltip(tooltip);
                        tooltip.add(Utils.formatRecipeTooltip("recipe.fairylights.hangingLights.string"));
                    }
                })
                .build();
    }

    private static boolean useInputsForTagBool(final ItemStack output, final String key, final boolean value) {
        final CompoundTag compound = StackData.get(output);
        return compound != null && compound.getBooleanOr(key, false) == value;
    }

    /*
     *  The JEI shown recipe is adding glowstone, eventually I should allow a recipe to provide a number of
     *  different recipe layouts the the input ingredients can be generated for so I could show applying a
     *  new light pattern as well.
     */
    private static GenericRecipe createHangingLightsAugmentation() {
        return new GenericRecipeBuilder(() -> HANGING_LIGHTS_AUGMENTATION, FairyLightItems.HANGING_LIGHTS)
                .withShape("F")
                .withIngredient('F', new BasicRegularIngredient(Ingredient.of(FairyLightItems.HANGING_LIGHTS)) {
                    @Override
                    public ImmutableList<ItemStack> getInputs() {
                        return this.ingredient.items()
                                .map(ItemStack::new)
                                .flatMap(stack -> {
                                    StackData.set(stack, new CompoundTag());
                                    return makeHangingLightsExamples(stack).stream();
                                }).collect(ImmutableList.toImmutableList());
                    }

                    @Override
                    public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
                        final ItemStack stack = output.copy();
                        final CompoundTag compound = StackData.get(stack);
                        if (compound == null) {
                            return ImmutableList.of();
                        }
                        stack.setCount(1);
                        return ImmutableList.of(ImmutableList.of(stack));
                    }

                    @Override
                    public void matched(final ItemStack ingredient, final CompoundTag nbt) {
                        final CompoundTag compound = StackData.get(ingredient);
                        if (compound != null) {
                            nbt.merge(compound);
                        }
                    }
                })
                .withAuxiliaryIngredient(new LightIngredient(true) {
                    @Override
                    public ImmutableList<ItemStack> getInputs() {
                        return ImmutableList.of();
                    }

                    @Override
                    public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
                        return ImmutableList.of();
                    }
                })
                .build();
    }

    private static ImmutableList<ItemStack> makeHangingLightsExamples(final ItemStack stack) {
        return ImmutableList.of(
                makeHangingLights(stack, DyeColor.CYAN, DyeColor.MAGENTA, DyeColor.CYAN, DyeColor.WHITE),
                makeHangingLights(stack, DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.CYAN, DyeColor.LIGHT_BLUE),
                makeHangingLights(stack, DyeColor.LIGHT_GRAY, DyeColor.PINK, DyeColor.CYAN, DyeColor.GREEN),
                makeHangingLights(stack, DyeColor.LIGHT_GRAY, DyeColor.PURPLE, DyeColor.LIGHT_GRAY, DyeColor.GREEN),
                makeHangingLights(stack, DyeColor.CYAN, DyeColor.YELLOW, DyeColor.CYAN, DyeColor.PURPLE)
        );
    }

    public static ItemStack makeHangingLights(final ItemStack base, final DyeColor... colors) {
        final ItemStack stack = base.copy();
        final CompoundTag compound = StackData.getOrEmpty(stack);
        final ListTag lights = new ListTag();
        for (final DyeColor color : colors) {
            lights.add(StackData.writeStack(DyeableItem.setColor(new ItemStack(FairyLightItems.FAIRY_LIGHT), color)));
        }
        compound.put("pattern", lights);
        HangingLightsConnectionItem.setString(compound, StringTypes.BLACK_STRING);
        StackData.set(stack, compound);
        return stack;
    }


    private static GenericRecipe createPennantBunting() {
        return new GenericRecipeBuilder(() -> PENNANT_BUNTING, FairyLightItems.PENNANT_BUNTING)
                .withShape("I-I")
                .withIngredient('I', Items.IRON_NUGGET)
                .withIngredient('-', Items.STRING)
                .withAuxiliaryIngredient(new PennantIngredient())
                .build();
    }

    private static GenericRecipe createTinselGarland() {
        return new GenericRecipeBuilder(() -> TINSEL_GARLAND, FairyLightItems.TINSEL)
                .withShape(" P ", "I-I", " D ")
                .withIngredient('P', Items.PAPER)
                .withIngredient('I', Items.IRON_NUGGET)
                .withIngredient('-', Items.STRING)
                .withIngredient('D', dyeSubtypeIngredient())
                .build();
    }

    private static GenericRecipe createPennantBuntingAugmentation() {
        return new GenericRecipeBuilder(() -> PENNANT_BUNTING_AUGMENTATION, FairyLightItems.PENNANT_BUNTING)
                .withShape("B")
                .withIngredient('B', new BasicRegularIngredient(Ingredient.of(FairyLightItems.PENNANT_BUNTING)) {
                    @Override
                    public ImmutableList<ItemStack> getInputs() {
                        return this.ingredient.items()
                                .map(ItemStack::new)
                                .flatMap(stack -> {
                                    StackData.set(stack, new CompoundTag());
                                    return makePennantExamples(stack).stream();
                                }).collect(ImmutableList.toImmutableList());
                    }

                    @Override
                    public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
                        final CompoundTag compound = StackData.get(output);
                        if (compound == null) {
                            return ImmutableList.of();
                        }
                        return ImmutableList.of(makePennantExamples(output));
                    }

                    @Override
                    public void matched(final ItemStack ingredient, final CompoundTag nbt) {
                        final CompoundTag compound = StackData.get(ingredient);
                        if (compound != null) {
                            nbt.merge(compound);
                        }
                    }
                })
                .withAuxiliaryIngredient(new PennantIngredient())
                .build();
    }

    private static ImmutableList<ItemStack> makePennantExamples(final ItemStack stack) {
        return ImmutableList.of(
                makePennant(stack, DyeColor.BLUE, DyeColor.YELLOW, DyeColor.RED),
                makePennant(stack, DyeColor.PINK, DyeColor.LIGHT_BLUE),
                makePennant(stack, DyeColor.ORANGE, DyeColor.WHITE),
                makePennant(stack, DyeColor.LIME, DyeColor.YELLOW)
        );
    }

    public static ItemStack makePennant(final ItemStack base, final DyeColor... colors) {
        final ItemStack stack = base.copy();
        final CompoundTag compound = StackData.getOrEmpty(stack);
        final ListTag pennants = new ListTag();
        for (final DyeColor color : colors) {
            final ItemStack pennant = new ItemStack(FairyLightItems.TRIANGLE_PENNANT);
            DyeableItem.setColor(pennant, color);
            pennants.add(StackData.writeStack(pennant));
        }
        compound.put("pattern", pennants);
        compound.put("text", StyledString.serialize(new StyledString()));
        StackData.set(stack, compound);
        return stack;
    }

    private static GenericRecipe createPennant(final Supplier<RecipeSerializer<GenericRecipe>> serializer, final Item item, final String pattern) {
        return new GenericRecipeBuilder(serializer, item)
                .withShape("- -", "PDP", pattern)
                .withIngredient('P', Items.PAPER)
                .withIngredient('-', Items.STRING)
                .withIngredient('D', dyeSubtypeIngredient())
                .build();
    }

    private static GenericRecipe createTrianglePennant() {
        return createPennant(() -> TRIANGLE_PENNANT, FairyLightItems.TRIANGLE_PENNANT, " P ");
    }

    private static GenericRecipe createSpearheadPennant() {
        return createPennant(() -> SPEARHEAD_PENNANT, FairyLightItems.SPEARHEAD_PENNANT, " PP");
    }

    private static GenericRecipe createSwallowtailPennant() {
        return createPennant(() -> SWALLOWTAIL_PENNANT, FairyLightItems.SWALLOWTAIL_PENNANT, "P P");
    }

    private static GenericRecipe createSquarePennant() {
        return createPennant(() -> SQUARE_PENNANT, FairyLightItems.SQUARE_PENNANT, "PPP");
    }

    private static GenericRecipe createFairyLight() {
        return createLight(() -> FAIRY_LIGHT, () -> FairyLightItems.FAIRY_LIGHT, b -> b
                .withShape(" I ", "IDI", " G ")
                .withIngredient('G', Items.GLASS_PANE)
        );
    }

    private static GenericRecipe createPaperLantern() {
        return createLight(() -> PAPER_LANTERN, () -> FairyLightItems.PAPER_LANTERN, b -> b
                .withShape(" I ", "PDP", "PPP")
                .withIngredient('P', Items.PAPER)
        );
    }

    private static GenericRecipe createOrbLantern() {
        return createLight(() -> ORB_LANTERN, () -> FairyLightItems.ORB_LANTERN, b -> b
                .withShape(" I ", "SDS", " W ")
                .withIngredient('S', Items.STRING)
                .withIngredient('W', Items.WOOL.white())
        );
    }

    private static GenericRecipe createFlowerLight() {
        return createLight(() -> FLOWER_LIGHT, () -> FairyLightItems.FLOWER_LIGHT, b -> b
                .withShape(" I ", "RDB", " Y ")
                .withIngredient('R', Items.POPPY)
                .withIngredient('Y', Items.DANDELION)
                .withIngredient('B', Items.BLUE_ORCHID)
        );
    }

    private static GenericRecipe createCandleLanternLight() {
        return createLight(() -> CANDLE_LANTERN_LIGHT, () -> FairyLightItems.CANDLE_LANTERN_LIGHT, b -> b
                .withShape(" I ", "GDG", "IGI")
                .withIngredient('G', Items.GOLD_NUGGET)
        );
    }

    private static GenericRecipe createOilLanternLight() {
        return createLight(() -> OIL_LANTERN_LIGHT, () -> FairyLightItems.OIL_LANTERN_LIGHT, b -> b
                .withShape(" I ", "SDS", "IGI")
                .withIngredient('S', Items.STICK)
                .withIngredient('G', Items.GLASS_PANE)
        );
    }

    private static GenericRecipe createJackOLantern() {
        return createLight(() -> JACK_O_LANTERN, () -> FairyLightItems.JACK_O_LANTERN, b -> b
                .withShape(" I ", "SDS", "GPG")
                .withIngredient('S', ItemTags.WOODEN_SLABS)
                .withIngredient('G', Items.TORCH)
                .withIngredient('P', Items.JACK_O_LANTERN)
        );
    }

    private static GenericRecipe createSkullLight() {
        return createLight(() -> SKULL_LIGHT, () -> FairyLightItems.SKULL_LIGHT, b -> b
                .withShape(" I ", "IDI", " B ")
                .withIngredient('B', Items.BONE)
        );
    }

    private static GenericRecipe createGhostLight() {
        return createLight(() -> GHOST_LIGHT, () -> FairyLightItems.GHOST_LIGHT, b -> b
                .withShape(" I ", "PDP", "IGI")
                .withIngredient('P', Items.PAPER)
                .withIngredient('G', Items.STAINED_GLASS_PANE.white())
        );
    }

    private static GenericRecipe createSpiderLight() {
        return createLight(() -> SPIDER_LIGHT, () -> FairyLightItems.SPIDER_LIGHT, b -> b
                .withShape(" I ", "WDW", "SES")
                .withIngredient('W', Items.COBWEB)
                .withIngredient('S', Items.STRING)
                .withIngredient('E', Items.SPIDER_EYE)
        );
    }

    private static GenericRecipe createWitchLight() {
        return createLight(() -> WITCH_LIGHT, () -> FairyLightItems.WITCH_LIGHT, b -> b
                .withShape(" I ", "BDW", " S ")
                .withIngredient('B', Items.GLASS_BOTTLE)
                .withIngredient('W', Items.WHEAT)
                .withIngredient('S', Items.STICK)
        );
    }

    private static GenericRecipe createSnowflakeLight() {
        return createLight(() -> SNOWFLAKE_LIGHT, () -> FairyLightItems.SNOWFLAKE_LIGHT, b -> b
                .withShape(" I ", "SDS", " G ")
                .withIngredient('S', Items.SNOWBALL)
                .withIngredient('G', Items.STAINED_GLASS_PANE.white())
        );
    }

    private static GenericRecipe createHeartLight() {
        return createLight(() -> HEART_LIGHT, () -> FairyLightItems.HEART_LIGHT, b -> b
                .withShape(" I ", "IDI", " G ")
                .withIngredient('G', Items.STAINED_GLASS_PANE.red())
        );
    }

    private static GenericRecipe createMoonLight() {
        return createLight(() -> MOON_LIGHT, () -> FairyLightItems.MOON_LIGHT, b -> b
                .withShape(" I ", "GDG", " C ")
                .withIngredient('G', Items.STAINED_GLASS_PANE.white())
                .withIngredient('C', Items.CLOCK)
        );
    }


    private static GenericRecipe createStarLight() {
        return createLight(() -> STAR_LIGHT, () -> FairyLightItems.STAR_LIGHT, b -> b
                .withShape(" I ", "PDP", " G ")
                .withIngredient('P', Items.STAINED_GLASS_PANE.white())
                .withIngredient('G', Items.GOLD_NUGGET)
        );
    }

    private static GenericRecipe createIcicleLights() {
        return createLight(() -> ICICLE_LIGHTS, () -> FairyLightItems.ICICLE_LIGHTS, b -> b
                .withShape(" I ", "GDG", " B ")
                .withIngredient('G', Items.GLASS_PANE)
                .withIngredient('B', Items.WATER_BUCKET)
        );
    }

    private static GenericRecipe createMeteorLight() {
        return createLight(() -> METEOR_LIGHT, () -> FairyLightItems.METEOR_LIGHT, b -> b
                .withShape(" I ", "GDG", "IPI")
                .withIngredient('G', Items.GLOWSTONE_DUST)
                .withIngredient('P', Items.PAPER)
        );
    }

    private static GenericRecipe createLight(final Supplier<? extends RecipeSerializer<GenericRecipe>> serializer, final Supplier<? extends Item> variant, final UnaryOperator<GenericRecipeBuilder> recipe) {
        return recipe.apply(new GenericRecipeBuilder(serializer))
                .withIngredient('I', Items.IRON_NUGGET)
                .withIngredient('D', dyeSubtypeIngredient())
                .withOutput(variant.get(), 4)
                .build();
    }

    private static class LightIngredient extends BasicAuxiliaryIngredient<ListTag> {
        private LightIngredient(final boolean isRequired) {
            super(LazyTagIngredient.of(Tags.LIGHTS), isRequired, 8);
        }

        @Override
        public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
            final CompoundTag compound = StackData.get(output);
            if (compound == null) {
                return ImmutableList.of();
            }
            final ListTag pattern = compound.getListOrEmpty("pattern");
            if (pattern.isEmpty()) {
                return ImmutableList.of();
            }
            final ImmutableList.Builder<ImmutableList<ItemStack>> lights = ImmutableList.builder();
            for (int i = 0; i < pattern.size(); i++) {
                lights.add(ImmutableList.of(StackData.readStack(pattern.get(i))));
            }
            return lights.build();
        }

        @Override
        public boolean dictatesOutputType() {
            return true;
        }

        @Override
        public ListTag accumulator() {
            return new ListTag();
        }

        @Override
        public void consume(final ListTag patternList, final ItemStack ingredient) {
            patternList.add(StackData.writeStack(ingredient));
        }

        @Override
        public boolean finish(final ListTag pattern, final CompoundTag nbt) {
            if (!pattern.isEmpty()) {
                nbt.put("pattern", pattern);
            }
            return false;
        }

        @Override
        public void addTooltip(final List<Component> tooltip) {
            tooltip.add(Utils.formatRecipeTooltip("recipe.fairylights.hangingLights.light"));
        }
    }

    private static class PennantIngredient extends BasicAuxiliaryIngredient<ListTag> {
        private PennantIngredient() {
            super(LazyTagIngredient.of(Tags.PENNANTS), true, 8);
        }

        @Override
        public ImmutableList<ImmutableList<ItemStack>> getInput(final ItemStack output) {
            final CompoundTag compound = StackData.get(output);
            if (compound == null) {
                return ImmutableList.of();
            }
            final ListTag pattern = compound.getListOrEmpty("pattern");
            if (pattern.isEmpty()) {
                return ImmutableList.of();
            }
            final ImmutableList.Builder<ImmutableList<ItemStack>> pennants = ImmutableList.builder();
            for (int i = 0; i < pattern.size(); i++) {
                pennants.add(ImmutableList.of(StackData.readStack(pattern.get(i))));
            }
            return pennants.build();
        }

        @Override
        public boolean dictatesOutputType() {
            return true;
        }

        @Override
        public ListTag accumulator() {
            return new ListTag();
        }

        @Override
        public void consume(final ListTag patternList, final ItemStack ingredient) {
            patternList.add(StackData.writeStack(ingredient));
        }

        @Override
        public boolean finish(final ListTag pattern, final CompoundTag nbt) {
            if (!pattern.isEmpty()) {
                nbt.put("pattern", pattern);
                nbt.put("text", StyledString.serialize(new StyledString()));
            }
            return false;
        }

        @Override
        public void addTooltip(final List<Component> tooltip) {
            tooltip.add(Utils.formatRecipeTooltip("recipe.fairylights.pennantBunting.pennant"));
        }
    }

    private static RecipeSerializer<GenericRecipe> lazySerializer(final Supplier<GenericRecipe> create) {
        final AtomicReference<RecipeSerializer<GenericRecipe>> self = new AtomicReference<>();
        self.set(serializer(() -> new GenericRecipe(self::get, create)));
        return self.get();
    }

    private static <T extends Recipe<?>> RecipeSerializer<T> serializer(final Supplier<T> factory) {
        return new RecipeSerializer<>(MapCodec.unit(factory), StreamCodec.of((buf, recipe) -> {}, buf -> factory.get()));
    }

    private static <T extends RecipeSerializer<?>> T register(final String name, Supplier<T> supplier) {
        Identifier identifier = Identifier.tryBuild(Constants.MOD_ID, name);
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, identifier, supplier.get());
    }

    public static void initialize() {
        Constants.LOG.info("Registering items");
    }
}
