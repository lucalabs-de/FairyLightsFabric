package de.lucalabs.fairylights.main.items;

import de.lucalabs.fairylights.main.util.StackData;
import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.connection.ConnectionTypes;
import de.lucalabs.fairylights.main.registries.FairyLightRegistries;
import de.lucalabs.fairylights.main.string.StringType;
import de.lucalabs.fairylights.main.string.StringTypes;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.TooltipDisplay;

public final class HangingLightsConnectionItem extends ConnectionItem {
    public HangingLightsConnectionItem(final Properties properties) {
        super(properties, ConnectionTypes.HANGING_LIGHTS);
    }

    public static StringType getString(final CompoundTag tag) {
        return Objects.requireNonNull(FairyLightRegistries.STRING_TYPES.getValue(Identifier.tryParse(tag.getStringOr("string", ""))));
    }

    public static void setString(final CompoundTag tag, final StringType string) {
        final Identifier name = FairyLightRegistries.STRING_TYPES.getKey(string);
        if (name == null) {
            throw new NullPointerException("Missing registry name: " + string);
        }
        tag.putString("string", name.toString());
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> tooltip, final TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        final CompoundTag compound = StackData.get(stack);
        if (compound != null) {
            final Identifier name = Identifier.tryParse(compound.getStringOr("string", ""));
            if (name != null) {
                tooltip.accept(Component.translatable("item." + name.getNamespace() + "." + name.getPath()).withStyle(ChatFormatting.GRAY));
            }
        }
        if (compound != null && compound.contains("pattern")) {
            final ListTag tagList = compound.getListOrEmpty("pattern");
            final int tagCount = tagList.size();
            if (tagCount > 0) {
                tooltip.accept(Component.empty());
            }
            for (int i = 0; i < tagCount; i++) {
                final ItemStack lightStack = StackData.readStack(tagList.get(i));
                tooltip.accept(lightStack.getHoverName());
                lightStack.getItem().appendHoverText(lightStack, context, display, tooltip, flag);
            }
        }
    }
}
