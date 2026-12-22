package de.lucalabs.fairylights.client.items;

import net.minecraft.util.Util;
import de.lucalabs.fairylights.main.jingle.CalendarEvent;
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
import de.lucalabs.fairylights.main.util.styled.StyledString;
import net.minecraft.ChatFormatting;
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
                return light.isEmpty() ? blankLightColor(index) : animatedColor(light);
            }
        },
        TEXT("text") {
            @Override
            int color(final ItemStack stack, final int index) {
                return textColor(StyledString.deserialize(StackData.getOrEmpty(stack).getCompoundOrEmpty("text")), index);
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

        /** The color of the n-th run of letters that share a color, starting over behind the last letter. */
        private static int textColor(final StyledString text, final int index) {
            if (text.isEmpty()) {
                return WHITE;
            }
            int runs = index % text.length();
            ChatFormatting color = text.styleAt(0).getColor();
            for (int i = 1; i < text.length() && runs > 0; i++) {
                final ChatFormatting next = text.styleAt(i).getColor();
                if (next != color) {
                    runs--;
                }
                color = next;
            }
            return StyledString.getColor(color);
        }

        private static int blankLightColor(final int index) {
            if (CalendarEvent.CHRISTMAS.isOccurringNow()) {
                return (index + Util.getMillis() / 2000) % 2 == 0 ? 0x7FCC19 : 0x993333;
            }
            if (CalendarEvent.HALLOWEEN.isOccurringNow()) {
                return index % 2 == 0 ? 0x8932B8 : 0xF9801D;
            }
            return HANGING_PATTERN_FALLBACK;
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
