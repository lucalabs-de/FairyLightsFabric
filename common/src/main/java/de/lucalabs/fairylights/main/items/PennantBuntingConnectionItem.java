package de.lucalabs.fairylights.main.items;

import de.lucalabs.fairylights.main.util.StackData;
import de.lucalabs.fairylights.main.connection.ConnectionTypes;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class PennantBuntingConnectionItem extends ConnectionItem {
    public PennantBuntingConnectionItem(final Item.Properties properties) {
        super(properties, ConnectionTypes.PENNANT_BUNTING);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> tooltip, final TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        final CompoundTag compound = StackData.get(stack);
        if (compound == null) {
            return;
        }
        if (compound.contains("text")) {
            final CompoundTag text = compound.getCompoundOrEmpty("text");
            final StyledString s = StyledString.deserialize(text);
            if (!s.isEmpty()) {
                tooltip.accept(Component.translatable("format.fairylights.text", s.toTextText()).withStyle(ChatFormatting.GRAY));
            }
        }
        if (compound.contains("pattern")) {
            final ListTag tagList = compound.getListOrEmpty("pattern");
            final int tagCount = tagList.size();
            if (tagCount > 0) {
                tooltip.accept(Component.empty());
            }
            for (int i = 0; i < tagCount; i++) {
                final ItemStack item = StackData.readStack(tagList.get(i));
                tooltip.accept(item.getHoverName());
            }
        }
    }
}
