package de.lucalabs.fairylights.main.items;

import de.lucalabs.fairylights.main.connection.ConnectionTypes;
import de.lucalabs.fairylights.main.util.StackData;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;

public class LetterBuntingConnectionItem extends ConnectionItem {
    public LetterBuntingConnectionItem(final Item.Properties properties) {
        super(properties.component(DataComponents.CUSTOM_DATA, CustomData.of(blank())), ConnectionTypes.LETTER_BUNTING);
    }

    /** A bunting always carries a text, so that the one in the hand matches the one that hangs from the player. */
    private static CompoundTag blank() {
        final CompoundTag data = new CompoundTag();
        data.put("text", StyledString.serialize(new StyledString()));
        return data;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> tooltip, final TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        final CompoundTag compound = StackData.getOrEmpty(stack);
        final StyledString text = StyledString.deserialize(compound.getCompoundOrEmpty("text"));
        if (!text.isEmpty()) {
            tooltip.accept(Component.translatable("format.fairylights.text", text.toTextText()).withStyle(ChatFormatting.GRAY));
        }
    }
}
