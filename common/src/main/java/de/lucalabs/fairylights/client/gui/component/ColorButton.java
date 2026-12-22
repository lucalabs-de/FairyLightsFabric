package de.lucalabs.fairylights.client.gui.component;

import de.lucalabs.fairylights.client.gui.LetteredConnectionEditor;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public final class ColorButton extends Button {
    private static final int TEX_U = 0;

    private static final int TEX_V = 0;

    private ChatFormatting displayColor;

    public ColorButton(final int x, final int y, final Component msg, final Button.OnPress onPress) {
        super(x, y, 20, 20, msg, onPress, DEFAULT_NARRATION);
    }

    public void setDisplayColor(final ChatFormatting color) {
        this.displayColor = color;
    }

    public ChatFormatting getDisplayColor() {
        return this.displayColor;
    }

    public void removeDisplayColor() {
        this.displayColor = null;
    }

    public boolean hasDisplayColor() {
        return this.displayColor != null;
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        // The text keeps the focus, so that typing goes on after a style was picked.
        return false;
    }

    @Override
    protected void extractContents(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float delta) {
        LetteredConnectionEditor.widget(graphics, this.getX(), this.getY(), TEX_U, this.isHovered ? TEX_V + this.height : TEX_V, this.width, this.height, 0xFFFFFFFF);
        if (this.displayColor != null) {
            LetteredConnectionEditor.widget(graphics, this.getX(), this.getY(), TEX_U + this.width, TEX_V, this.width, this.height, 0xFFFFFFFF);
            LetteredConnectionEditor.widget(graphics, this.getX(), this.getY(), TEX_U + this.width, TEX_V + this.height, this.width, this.height,
                    ARGB.opaque(StyledString.getColor(this.displayColor)));
        }
    }
}
