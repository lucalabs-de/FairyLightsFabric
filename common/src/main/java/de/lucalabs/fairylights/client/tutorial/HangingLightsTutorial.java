package de.lucalabs.fairylights.client.tutorial;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.main.util.Tags;
import de.lucalabs.fairylights.platform.Services;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;

/** Once a light enters the inventory, a toast suggests crafting hanging lights, until the player did. */
public final class HangingLightsTutorial {
    private static final HangingLightsTutorial INSTANCE = new HangingLightsTutorial();

    private enum Progress { NONE, HANGING_LIGHTS, COMPLETE }

    private Progress progress = null;

    private ItemToast toast;

    private HangingLightsTutorial() {
    }

    public static void tick() {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && !minecraft.isPaused()) {
            INSTANCE.tick(minecraft.player);
        }
    }

    private void tick(final LocalPlayer player) {
        if (this.progress == null) {
            this.set(read());
        }
        if (this.progress == Progress.COMPLETE) {
            return;
        }
        final boolean hasLight = player.getInventory().contains(Tags.LIGHTS) || player.containerMenu.getCarried().is(Tags.LIGHTS);
        if (this.progress == Progress.NONE) {
            if (hasLight) {
                this.set(Progress.HANGING_LIGHTS);
            }
        } else if (!hasLight) {
            this.set(Progress.NONE);
        } else if (hasHangingLights(player)) {
            this.set(Progress.COMPLETE);
        }
    }

    private static boolean hasHangingLights(final LocalPlayer player) {
        return player.containerMenu.getCarried().is(FairyLightItems.HANGING_LIGHTS)
                || player.getInventory().contains((ItemStack stack) -> stack.is(FairyLightItems.HANGING_LIGHTS))
                || player.getStats().getValue(Stats.ITEM_CRAFTED.get(FairyLightItems.HANGING_LIGHTS)) > 0;
    }

    private void set(final Progress progress) {
        this.progress = progress;
        if (this.toast != null) {
            this.toast.hide();
            this.toast = null;
        }
        if (progress == Progress.HANGING_LIGHTS) {
            final Minecraft minecraft = Minecraft.getInstance();
            this.toast = new ItemToast(minecraft.font, new ItemStack(FairyLightItems.HANGING_LIGHTS),
                    Component.translatable("tutorial.fairylights.craft_hanging_lights.title"),
                    Component.translatable("tutorial.fairylights.craft_hanging_lights.description"));
            minecraft.gui.toastManager().addToast(this.toast);
        }
        write(progress);
    }

    private static Path file() {
        return Services.PLATFORM.getConfigDirectory().resolve("fairylights-tutorial.txt");
    }

    private static Progress read() {
        try {
            return Files.exists(file()) ? Progress.valueOf(Files.readString(file()).trim()) : Progress.NONE;
        } catch (final IOException | IllegalArgumentException e) {
            Constants.LOG.warn("Could not read the tutorial progress, starting over", e);
            return Progress.NONE;
        }
    }

    private static void write(final Progress progress) {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), progress.name());
        } catch (final IOException e) {
            Constants.LOG.warn("Could not save the tutorial progress", e);
        }
    }
}
