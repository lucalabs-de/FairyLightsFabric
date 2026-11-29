package de.lucalabs.fairylights.feature.light;

import de.lucalabs.fairylights.util.MathHelper;
import java.util.Locale;
import net.minecraft.util.Mth;

public enum LightPattern {
    STEADY,
    CHASE,
    ALTERNATE,
    RAINBOW,
    FESTIVE;

    public static final int KEEP_COLOR = -1;

    private static final float DIM = 0.2F;
    private static final float CHASE_SPEED = 6.0F;
    private static final int CHASE_LENGTH = 4;
    private static final float ALTERNATE_SPEED = 1.5F;
    private static final float RAINBOW_SPEED = 0.15F;
    private static final float RAINBOW_SPREAD = 0.1F;
    private static final float FESTIVE_SPEED = 2.0F;
    private static final int[] FESTIVE_COLORS = {0xE02020, 0x20C020, 0x2060E0, 0xF0C020};

    public static LightPattern byName(final String name) {
        for (final LightPattern pattern : values()) {
            if (pattern.getName().equals(name)) {
                return pattern;
            }
        }
        return STEADY;
    }

    public String getName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public LightPattern next() {
        final LightPattern[] all = values();
        return all[(this.ordinal() + 1) % all.length];
    }

    public float brightness(final int index, final float seconds) {
        return switch (this) {
            case CHASE -> MathHelper.mod(index - seconds * CHASE_SPEED, CHASE_LENGTH) < 1.0F ? 1.0F : DIM;
            case ALTERNATE -> (index + (int) (seconds * ALTERNATE_SPEED) & 1) == 0 ? 1.0F : DIM;
            default -> 1.0F;
        };
    }

    public int color(final int index, final float seconds) {
        return switch (this) {
            case RAINBOW -> Mth.hsvToRgb(MathHelper.mod(seconds * RAINBOW_SPEED + index * RAINBOW_SPREAD, 1.0F), 1.0F, 1.0F);
            case FESTIVE -> FESTIVE_COLORS[Math.floorMod(index + (int) (seconds * FESTIVE_SPEED), FESTIVE_COLORS.length)];
            default -> KEEP_COLOR;
        };
    }
}
