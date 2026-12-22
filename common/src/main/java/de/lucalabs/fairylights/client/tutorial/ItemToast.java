package de.lucalabs.fairylights.client.tutorial;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** A toast in the look of the game's tutorial, with an item as its icon. It stays until it is hidden. */
final class ItemToast implements Toast {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("toast/tutorial");
    private static final int TITLE_COLOR = 0xFF500050;
    private static final int TEXT_LEFT = 30;
    private static final int LINE_HEIGHT = 11;
    private static final int PADDING = 10;

    private final ItemStack icon;
    private final List<FormattedCharSequence> lines = new ArrayList<>();
    private Visibility visibility = Visibility.SHOW;

    ItemToast(final Font font, final ItemStack icon, final Component title, final Component text) {
        this.icon = icon;
        final int textWidth = this.width() - TEXT_LEFT - 4;
        this.lines.addAll(font.split(title.copy().withColor(TITLE_COLOR), textWidth));
        this.lines.addAll(font.split(text, textWidth));
    }

    void hide() {
        this.visibility = Visibility.HIDE;
    }

    @Override
    public Visibility getWantedVisibility() {
        return this.visibility;
    }

    @Override
    public void update(final ToastManager manager, final long fullyVisibleForMs) {
    }

    @Override
    public int height() {
        return PADDING + this.lines.size() * LINE_HEIGHT;
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, final Font font, final long fullyVisibleForMs) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, 0, 0, this.width(), this.height());
        graphics.item(this.icon, 8, 8);
        for (int i = 0; i < this.lines.size(); i++) {
            graphics.text(font, this.lines.get(i), TEXT_LEFT, 7 + i * LINE_HEIGHT, 0xFF000000, false);
        }
    }
}
