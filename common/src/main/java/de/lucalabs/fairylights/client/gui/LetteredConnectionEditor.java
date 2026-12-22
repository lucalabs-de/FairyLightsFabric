package de.lucalabs.fairylights.client.gui;

import de.lucalabs.fairylights.Common;
import de.lucalabs.fairylights.main.connection.Connection;
import de.lucalabs.fairylights.main.connection.Lettered;
import de.lucalabs.fairylights.main.connection.PlayerAction;
import de.lucalabs.fairylights.main.net.clientbound.OpenEditLetteredConnectionScreenMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

/** Opens the text editor of the connections that carry a text. */
public final class LetteredConnectionEditor {
    private static final Identifier WIDGETS_TEXTURE = Common.id("textures/gui/widgets.png");

    private static final int TEXTURE_SIZE = 256;

    /** How long to wait for a connection that the server announced before it sent the connection itself. */
    private static final int PATIENCE_TICKS = 40;

    private static OpenEditLetteredConnectionScreenMessage pending;

    private static long pendingUntil;

    private LetteredConnectionEditor() {
    }

    public static void open(final OpenEditLetteredConnectionScreenMessage message) {
        final Level world = Minecraft.getInstance().level;
        if (world != null) {
            pending = message;
            pendingUntil = world.getGameTime() + PATIENCE_TICKS;
            openPending();
        }
    }

    public static void openPending() {
        final Level world = Minecraft.getInstance().level;
        if (pending == null) {
            return;
        }
        if (world == null || world.getGameTime() > pendingUntil) {
            pending = null;
            return;
        }
        pending.connection().findLettered(world).ifPresent(connection -> {
            pending = null;
            show(connection);
        });
    }

    /** @return true when the action opened the editor instead of being meant for the server */
    public static boolean handles(final Connection connection, final PlayerAction action) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (action == PlayerAction.INTERACT && connection instanceof Lettered && minecraft.player.isShiftKeyDown()) {
            show(connection);
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static <C extends Connection & Lettered> void show(final Connection connection) {
        Minecraft.getInstance().gui.setScreen(new EditLetteredConnectionScreen<>((C) connection));
    }

    public static void widget(final GuiGraphicsExtractor graphics, final int x, final int y, final int u, final int v, final int width, final int height, final int color) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS_TEXTURE, x, y, u, v, width, height, TEXTURE_SIZE, TEXTURE_SIZE, color);
    }
}
