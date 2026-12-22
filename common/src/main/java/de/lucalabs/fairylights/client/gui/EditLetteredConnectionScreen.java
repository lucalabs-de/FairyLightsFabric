package de.lucalabs.fairylights.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import de.lucalabs.fairylights.client.gui.component.ColorButton;
import de.lucalabs.fairylights.client.gui.component.PaletteButton;
import de.lucalabs.fairylights.client.gui.component.StyledTextFieldWidget;
import de.lucalabs.fairylights.client.gui.component.ToggleButton;
import de.lucalabs.fairylights.main.connection.Connection;
import de.lucalabs.fairylights.main.connection.Lettered;
import de.lucalabs.fairylights.main.net.serverbound.EditLetteredConnectionMessage;
import de.lucalabs.fairylights.main.util.styled.StyledString;
import de.lucalabs.fairylights.main.util.styled.StylingPresence;
import de.lucalabs.fairylights.platform.Services;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class EditLetteredConnectionScreen<C extends Connection & Lettered> extends Screen {
    private final C connection;

    private StyledTextFieldWidget textField;

    private Button doneBtn;

    private Button cancelBtn;

    private ColorButton colorBtn;

    private ToggleButton boldBtn;

    private ToggleButton italicBtn;

    private ToggleButton underlineBtn;

    private ToggleButton strikethroughBtn;

    private PaletteButton paletteBtn;

    public EditLetteredConnectionScreen(final C connection) {
        super(Component.translatable("fairylights.editLetteredConnection"));
        this.connection = connection;
    }

    @Override
    public void init() {
        final int pad = 4;
        final int buttonWidth = 150;
        this.doneBtn = this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            Services.Client.NETWORKING.send(EditLetteredConnectionMessage.create(this.connection, this.textField.getValue()));
            this.onClose();
        }).bounds(this.width / 2 - pad - buttonWidth, this.height / 4 + 120 + 12, buttonWidth, 20).build());
        this.cancelBtn = this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> this.onClose()).bounds(this.width / 2 + pad, this.height / 4 + 120 + 12, buttonWidth, 20).build());
        final int textFieldX = this.width / 2 - 150;
        final int textFieldY = this.height / 2 - 10;
        int buttonX = textFieldX;
        final int buttonY = textFieldY - 25;
        final int bInc = 24;
        this.colorBtn = this.addRenderableWidget(new ColorButton(buttonX, buttonY, Component.empty(), b -> this.paletteBtn.visible = !this.paletteBtn.visible));
        this.paletteBtn = this.addRenderableWidget(new PaletteButton(buttonX - 4, buttonY - 30, this.colorBtn, Component.translatable("fairylights.color"), b -> this.textField.updateStyling(this.colorBtn.getDisplayColor(), true)));
        this.boldBtn = this.addRenderableWidget(new ToggleButton(buttonX += bInc, buttonY, 40, 0, Component.empty(), b -> this.updateStyleButton(ChatFormatting.BOLD, this.boldBtn)));
        this.italicBtn = this.addRenderableWidget(new ToggleButton(buttonX += bInc, buttonY, 60, 0, Component.empty(), b -> this.updateStyleButton(ChatFormatting.ITALIC, this.italicBtn)));
        this.underlineBtn = this.addRenderableWidget(new ToggleButton(buttonX += bInc, buttonY, 80, 0, Component.empty(), b -> this.updateStyleButton(ChatFormatting.UNDERLINE, this.underlineBtn)));
        this.strikethroughBtn = this.addRenderableWidget(new ToggleButton(buttonX += bInc, buttonY, 100, 0, Component.empty(), b -> this.updateStyleButton(ChatFormatting.STRIKETHROUGH, this.strikethroughBtn)));
        this.textField = new StyledTextFieldWidget(this.font, this.colorBtn, this.boldBtn, this.italicBtn, this.underlineBtn, this.strikethroughBtn, textFieldX, textFieldY, 300, 20, Component.translatable("fairylights.letteredText"));
        this.textField.setValue(this.connection.getText());
        this.textField.setCaretStart();
        this.textField.setIsBlurable(false);
        this.textField.registerChangeListener(this::validateText);
        this.textField.setCharInputTransformer(this.connection.getInputTransformer());
        this.addRenderableWidget(this.textField);
        this.paletteBtn.visible = false;
        final StylingPresence ss = this.connection.getSupportedStyling();
        this.colorBtn.visible = ss.hasColor();
        this.boldBtn.visible = ss.hasBold();
        this.italicBtn.visible = ss.hasItalic();
        this.underlineBtn.visible = ss.hasUnderline();
        this.strikethroughBtn.visible = ss.hasStrikethrough();
        this.setInitialFocus(this.textField);
    }

    private void validateText(final StyledString text) {
        this.doneBtn.active = this.connection.isSupportedText(text) && !this.connection.getText().equals(text);
    }

    @Override
    public void tick() {
        final Window window = this.minecraft.getWindow();
        final int x = (int) this.minecraft.mouseHandler.getScaledXPos(window);
        final int y = (int) this.minecraft.mouseHandler.getScaledYPos(window);
        this.textField.update(x, y);
    }

    @Override
    public boolean keyPressed(final KeyEvent event) {
        this.paletteBtn.visible = false;
        if (isControlOp(event, InputConstants.KEY_B)) {
            this.toggleStyleButton(ChatFormatting.BOLD, this.boldBtn);
            return true;
        } else if (isControlOp(event, InputConstants.KEY_I)) {
            this.toggleStyleButton(ChatFormatting.ITALIC, this.italicBtn);
            return true;
        } else if (isControlOp(event, InputConstants.KEY_U)) {
            this.toggleStyleButton(ChatFormatting.UNDERLINE, this.underlineBtn);
            return true;
        } else if (isControlOp(event, InputConstants.KEY_S)) {
            this.toggleStyleButton(ChatFormatting.STRIKETHROUGH, this.strikethroughBtn);
            return true;
        } else if (super.keyPressed(event)) {
            return true;
        } else if (event.isConfirmation() && this.doneBtn.active) {
            this.doneBtn.onPress(event);
            return true;
        }
        return false;
    }

    private void toggleStyleButton(final ChatFormatting styling, final ToggleButton btn) {
        btn.setValue(!btn.getValue());
        this.updateStyleButton(styling, btn);
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        this.paletteBtn.visible = false;
        return this.textField.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        for (final ToggleButton button : List.of(this.boldBtn, this.italicBtn, this.underlineBtn, this.strikethroughBtn)) {
            button.release();
        }
        return super.mouseReleased(event);
    }

    private void updateStyleButton(final ChatFormatting styling, final ToggleButton btn) {
        if (btn.visible) {
            this.textField.updateStyling(styling, btn.getValue());
        }
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        final String allowed = this.connection.getAllowedDescription();
        if (!allowed.isEmpty()) {
            graphics.text(this.font,
                    Component.translatable("fairylights.editLetteredConnection.allowed_characters", allowed).withStyle(ChatFormatting.GRAY),
                    this.textField.getX(), this.textField.getY() + 24, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public static boolean isControlOp(final KeyEvent event, final int key) {
        return event.key() == key && event.hasControlDownWithQuirk() && !event.hasShiftDown() && !event.hasAltDown();
    }
}
