package de.lucalabs.fairylights.client.gui.component;

import de.lucalabs.fairylights.client.gui.LetteredConnectionEditor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

public class ToggleButton extends Button {
    private final int u;

    private final int v;

    private boolean value;

    private boolean pressed;

    public ToggleButton(final int x, final int y, final int u, final int v, final Component msg, final Button.OnPress pressable) {
        super(x, y, 20, 20, msg, pressable, DEFAULT_NARRATION);
        this.u = u;
        this.v = v;
    }

    public void setValue(final boolean value) {
        this.value = value;
    }

    public boolean getValue() {
        return this.value;
    }

    @Override
    public void onPress(final InputWithModifiers input) {
        this.value = !this.value;
        this.pressed = true;
        super.onPress(input);
    }

    public void release() {
        this.pressed = false;
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        // The text keeps the focus, so that typing goes on after a style was picked.
        return false;
    }

    @Override
    protected void extractContents(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float delta) {
        final boolean lit = this.isHovered ? this.pressed : this.value;
        final int state = lit ? 2 : this.isHovered ? 1 : 0;
        LetteredConnectionEditor.widget(graphics, this.getX(), this.getY(), this.u, this.v + this.height * state, this.width, this.height, 0xFFFFFFFF);
    }
}
