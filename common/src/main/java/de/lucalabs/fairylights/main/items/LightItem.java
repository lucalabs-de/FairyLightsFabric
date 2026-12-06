package de.lucalabs.fairylights.main.items;

import de.lucalabs.fairylights.main.util.StackData;
import de.lucalabs.fairylights.main.blocks.LightBlock;
import de.lucalabs.fairylights.platform.Services;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.TooltipDisplay;

public class LightItem extends BlockItem {
    private final LightBlock light;

    public LightItem(final LightBlock light, final Properties properties) {
        super(light, properties);
        this.light = light;
    }

    @Override
    public LightBlock getBlock() {
        return this.light;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> tooltip, final TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        final CompoundTag tag = StackData.get(stack);
        if (tag != null) {
            if (tag.getBooleanOr("twinkle", false)) {
                tooltip.accept(Component.translatable("item.fairylights.twinkle").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
            if (tag.contains("colors")) {
                final ListTag colors = tag.getListOrEmpty("colors");
                for (int i = 0; i < colors.size(); i++) {
                    tooltip.accept(DyeableItem.getColorName(colors.getIntOr(i, 0)).copy().withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }
}
