package de.lucalabs.fairylights.main.items;

import de.lucalabs.fairylights.main.util.StackData;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import de.lucalabs.fairylights.main.util.OreDictUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

public final class DyeableItem {
    private DyeableItem() {
    }

    public static Component getColorName(final int color) {
        final int r = color >> 16 & 0xFF;
        final int g = color >> 8 & 0xFF;
        final int b = color & 0xFF;
        DyeColor closest = DyeColor.WHITE;
        int closestDist = Integer.MAX_VALUE;
        for (final DyeColor dye : DyeColor.values()) {
            final int dyeColor = getColor(dye);
            if (dyeColor == color) {
                closest = dye;
                closestDist = 0;
                break;
            }
            final int dr = dyeColor >> 16 & 0xFF;
            final int dg = dyeColor >> 8 & 0xFF;
            final int db = dyeColor & 0xFF;
            final int dist = (dr - r) * (dr - r) + (dg - g) * (dg - g) + (db - b) * (db - b);
            if (dist < closestDist) {
                closest = dye;
                closestDist = dist;
            }
        }
        final Component colorName = Component.translatable("color.fairylights." + closest.getName());
        return closestDist == 0 ? colorName : Component.translatable("format.fairylights.dyed_colored", colorName);
    }

    public static Component getDisplayName(final ItemStack stack, final Component name) {
        return Component.translatable("format.fairylights.colored", getColorName(getColor(stack)), name);
    }

    public static boolean applyDye(final List<ItemStack> pattern, final int feature, final ItemStack dye, final Player player) {
        if (pattern.isEmpty() || !OreDictUtils.isDye(dye)) {
            return false;
        }
        final int index = feature % pattern.size();
        final ItemStack target = pattern.get(index);
        final boolean plainColor = target.getItem() instanceof PennantItem
                || target.getItem() instanceof ColorLightItem && !StackData.getOrEmpty(target).contains("colors");
        final int color = getColor(OreDictUtils.getDyeColor(dye));
        if (!plainColor || getColor(target) == color) {
            return false;
        }
        pattern.set(index, setColor(target.copy(), color));
        if (!player.getAbilities().instabuild) {
            dye.shrink(1);
        }
        return true;
    }

    public static int getColor(final DyeColor color) {
        if (color == DyeColor.BLACK) {
            return 0x323232;
        }
        if (color == DyeColor.GRAY) {
            return 0x606060;
        }
        return color.getTextureDiffuseColor() & 0xFFFFFF;
    }

    public static Optional<DyeColor> getDyeColor(final ItemStack stack) {
        final int color = getColor(stack);
        return Arrays.stream(DyeColor.values()).filter(dye -> getColor(dye) == color).findFirst();
    }

    public static ItemStack setColor(final ItemStack stack, final DyeColor dye) {
        return setColor(stack, getColor(dye));
    }

    public static ItemStack setColor(final ItemStack stack, final int color) {
        StackData.update(stack, tag -> setColor(tag, color));
        return stack;
    }

    public static CompoundTag setColor(final CompoundTag tag, final DyeColor dye) {
        return setColor(tag, getColor(dye));
    }

    public static CompoundTag setColor(final CompoundTag tag, final int color) {
        tag.putInt("color", color);
        return tag;
    }

    public static int getColor(final ItemStack stack) {
        final CompoundTag tag = StackData.get(stack);
        return tag != null ? getColor(tag) : 0xFFFFFF;
    }

    public static int getColor(final CompoundTag tag) {
        return tag.contains("color") ? tag.getIntOr("color", 0) : 0xFFFFFF;
    }
}
