package de.lucalabs.fairylights.client.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.feature.light.ColorChangingBehavior;
import de.lucalabs.fairylights.main.items.DyeableItem;
import de.lucalabs.fairylights.main.items.HangingLightsConnectionItem;
import de.lucalabs.fairylights.main.string.StringTypes;
import de.lucalabs.fairylights.main.util.StackData;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public record StackTint(Kind kind, int index) implements ItemTintSource {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "stack");

    private static final int HANGING_PATTERN_FALLBACK = 0xFFD584;
    private static final int WHITE = 0xFFFFFF;

    public static final MapCodec<StackTint> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Kind.CODEC.fieldOf("kind").forGetter(StackTint::kind),
            Codec.INT.optionalFieldOf("index", 0).forGetter(StackTint::index)
    ).apply(instance, StackTint::new));

    public static void register() {
        ItemTintSources.ID_MAPPER.put(ID, CODEC);
    }

    @Override
    public int calculate(final ItemStack stack, final ClientLevel level, final LivingEntity entity) {
        return ARGB.opaque(this.kind.color(stack, this.index));
    }

    @Override
    public MapCodec<StackTint> type() {
        return CODEC;
    }

    public enum Kind implements StringRepresentable {
        LIGHT("light") {
            @Override
            int color(final ItemStack stack, final int index) {
                return animatedColor(stack);
            }
        },
        DYED("dyed") {
            @Override
            int color(final ItemStack stack, final int index) {
                return DyeableItem.getColor(stack);
            }
        },
        STRING("string") {
            @Override
            int color(final ItemStack stack, final int index) {
                final CompoundTag tag = StackData.get(stack);
                return (tag != null ? HangingLightsConnectionItem.getString(tag) : StringTypes.BLACK_STRING).color();
            }
        },
        HANGING_PATTERN("hanging_pattern") {
            @Override
            int color(final ItemStack stack, final int index) {
                final ItemStack light = patternStack(stack, index);
                return light.isEmpty() ? HANGING_PATTERN_FALLBACK : animatedColor(light);
            }
        },
        BUNTING_PATTERN("bunting_pattern") {
            @Override
            int color(final ItemStack stack, final int index) {
                final ItemStack light = patternStack(stack, index);
                return light.isEmpty() ? WHITE : DyeableItem.getColor(light);
            }
        };

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final String name;

        Kind(final String name) {
            this.name = name;
        }

        abstract int color(ItemStack stack, int index);

        @Override
        public String getSerializedName() {
            return this.name;
        }

        private static int animatedColor(final ItemStack stack) {
            return ColorChangingBehavior.exists(stack) ? ColorChangingBehavior.animate(stack) : DyeableItem.getColor(stack);
        }

        private static ItemStack patternStack(final ItemStack stack, final int index) {
            final CompoundTag tag = StackData.get(stack);
            if (tag == null) {
                return ItemStack.EMPTY;
            }
            final ListTag pattern = tag.getListOrEmpty("pattern");
            return pattern.isEmpty() ? ItemStack.EMPTY : StackData.readStack(pattern.get(index % pattern.size()));
        }
    }
}
