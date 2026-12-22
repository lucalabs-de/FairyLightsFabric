package de.lucalabs.fairylights.client.gui;

import de.lucalabs.fairylights.Common;
import de.lucalabs.fairylights.client.events.ClientEventHandler;
import de.lucalabs.fairylights.main.connection.HangingLightsConnection;
import de.lucalabs.fairylights.main.jingle.Jingle;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Names the jingle that the hanging lights under the crosshair play. */
public final class JingleOverlay {
    public static final Identifier ID = Common.id("jingle");

    private JingleOverlay() {
    }

    public static void extractRenderState(final GuiGraphicsExtractor graphics, final DeltaTracker delta) {
        if (ClientEventHandler.getHitConnection() instanceof final HangingLightsConnection connection) {
            final Jingle jingle = connection.getPlayingJingle();
            if (jingle != null) {
                line(graphics, "Song: " + jingle.getTitle(), 0);
                line(graphics, "Artist: " + jingle.getArtist(), 1);
            }
        }
    }

    private static void line(final GuiGraphicsExtractor graphics, final String text, final int row) {
        final Font font = Minecraft.getInstance().font;
        final int x = graphics.guiWidth() - 2 - font.width(text);
        final int y = 2 + row * font.lineHeight;
        graphics.fill(x - 1, y - 1, x + font.width(text) + 1, y + font.lineHeight - 1, 0x90505050);
        graphics.text(font, text, x, y, 0xFFE0E0E0, false);
    }
}
