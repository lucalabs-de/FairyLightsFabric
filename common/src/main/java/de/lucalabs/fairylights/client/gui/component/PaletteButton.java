package de.lucalabs.fairylights.client.gui.component;

import de.lucalabs.fairylights.client.gui.LetteredConnectionEditor;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.ArrayUtils;

public class PaletteButton extends Button {
    private static final int TEX_U = 0;

    private static final int TEX_V = 40;

    private static final int SELECT_U = 28;

    private static final int SELECT_V = 40;

    private static final int COLOR_U = 34;

    private static final int COLOR_V = 40;

    private static final int COLOR_WIDTH = 6;

    private static final int COLOR_HEIGHT = 6;

    private static final ChatFormatting[] IDX_COLOR = {ChatFormatting.WHITE, ChatFormatting.GRAY, ChatFormatting.DARK_GRAY, ChatFormatting.BLACK, ChatFormatting.RED, ChatFormatting.DARK_RED, ChatFormatting.YELLOW, ChatFormatting.GOLD, ChatFormatting.LIGHT_PURPLE, ChatFormatting.DARK_PURPLE, ChatFormatting.GREEN, ChatFormatting.DARK_GREEN, ChatFormatting.BLUE, ChatFormatting.DARK_BLUE, ChatFormatting.AQUA, ChatFormatting.DARK_AQUA};

    private final ColorButton colorBtn;

    public PaletteButton(final int x, final int y, final ColorButton colorBtn, final Component msg, final Button.OnPress pressable) {
        super(x, y, 28, 28, msg, pressable, DEFAULT_NARRATION);
        this.colorBtn = colorBtn;
    }

    @Override
    public void onPress(final InputWithModifiers input) {
        this.colorBtn.setDisplayColor(IDX_COLOR[(ArrayUtils.indexOf(IDX_COLOR, this.colorBtn.getDisplayColor()) + 1) % IDX_COLOR.length]);
        super.onPress(input);
    }

    @Override
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        final int idx = this.getMouseOverIndex(event.x(), event.y());
        if (idx > -1) {
            this.colorBtn.setDisplayColor(IDX_COLOR[idx]);
            super.onPress(event);
        }
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        // The text keeps the focus, so that typing goes on after a style was picked.
        return false;
    }

    @Override
    protected void extractContents(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float delta) {
        LetteredConnectionEditor.widget(graphics, this.getX(), this.getY(), TEX_U, TEX_V, this.width, this.height, 0xFFFFFFFF);
        if (this.colorBtn.hasDisplayColor()) {
            this.cell(graphics, ArrayUtils.indexOf(IDX_COLOR, this.colorBtn.getDisplayColor()), SELECT_U, SELECT_V, 0xFFFFFFFF);
        }
        for (int i = 0; i < IDX_COLOR.length; i++) {
            this.cell(graphics, i, COLOR_U, COLOR_V, ARGB.opaque(StyledString.getColor(IDX_COLOR[i])));
        }
        final int selectIndex = this.getMouseOverIndex(mouseX, mouseY);
        if (selectIndex > -1) {
            this.cell(graphics, selectIndex, SELECT_U, SELECT_V, 0x80FFFFFF);
        }
    }

    private void cell(final GuiGraphicsExtractor graphics, final int index, final int u, final int v, final int color) {
        LetteredConnectionEditor.widget(graphics, this.getX() + 2 + index % 4 * 6, this.getY() + 2 + index / 4 * 6, u, v, COLOR_WIDTH, COLOR_HEIGHT, color);
    }

    private int getMouseOverIndex(final double mouseX, final double mouseY) {
        final int relX = Mth.floor(mouseX - this.getX() - 3);
        final int relY = Mth.floor(mouseY - this.getY() - 3);
        if (relX < 0 || relY < 0 || relX > 22 || relY > 22) {
            return -1;
        }
        final int bucketX = relX % 6;
        final int bucketY = relY % 6;
        if (bucketX > 3 || bucketY > 3) {
            return -1;
        }
        final int x = relX / 6;
        final int y = relY / 6;
        return x + y * 4;
    }
}
