package de.lucalabs.fairylights.main.util.styled;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;
import org.jetbrains.annotations.NotNull;
import java.util.Locale;

public final class Style implements Comparable<Style> {
    private static final int COLOR_MASK = 0xF;

    private static final int OBFUSCATED_MASK = 0x10;

    private static final int BOLD_MASK = 0x20;

    private static final int STRIKETHROUGH_MASK = 0x40;

    private static final int UNDERLINE_MASK = 0x80;

    private static final int ITALIC_MASK = 0x100;

    private static final int FANCY_MASK = OBFUSCATED_MASK | BOLD_MASK | STRIKETHROUGH_MASK | UNDERLINE_MASK | ITALIC_MASK;

    private final int value;

    public Style() {
        this(ChatFormatting.WHITE, false, false, false, false, false);
    }

    public Style(final ChatFormatting color, final boolean isBold, final boolean isStrikethrough, final boolean isUnderline, final boolean isItalic, final boolean isObfuscated) {
        this(Style.pack(color, isBold, isStrikethrough, isUnderline, isItalic, isObfuscated));
    }

    public Style(final int value) {
        this.value = value;
    }

    public int packed() {
        return this.value;
    }

    public ChatFormatting getColor() {
        return ChatFormatting.values()[this.value & COLOR_MASK];
    }

    public boolean isObfuscated() {
        return (this.value & OBFUSCATED_MASK) != 0;
    }

    public boolean isBold() {
        return (this.value & BOLD_MASK) != 0;
    }

    public boolean isStrikethrough() {
        return (this.value & STRIKETHROUGH_MASK) != 0;
    }

    public boolean isUnderline() {
        return (this.value & UNDERLINE_MASK) != 0;
    }

    public boolean isItalic() {
        return (this.value & ITALIC_MASK) != 0;
    }

    public boolean isPlain() {
        return (this.value & FANCY_MASK) == 0;
    }

    public Style withColor(final ChatFormatting color) {
        if (!isColor(color)) {
            throw new IllegalArgumentException("Invalid color formatting: " + color.name().toLowerCase(Locale.ROOT));
        }
        return new Style(color.ordinal() | this.value & FANCY_MASK);
    }

    public Style withBold(final boolean isBold) {
        return new Style(isBold ? this.value | BOLD_MASK : this.value & ~BOLD_MASK);
    }

    public Style withStrikethrough(final boolean isStrikethrough) {
        return new Style(isStrikethrough ? this.value | STRIKETHROUGH_MASK : this.value & ~STRIKETHROUGH_MASK);
    }

    public Style withUnderline(final boolean isUnderline) {
        return new Style(isUnderline ? this.value | UNDERLINE_MASK : this.value & ~UNDERLINE_MASK);
    }

    public Style withItalic(final boolean isItalic) {
        return new Style(isItalic ? this.value | ITALIC_MASK : this.value & ~ITALIC_MASK);
    }

    public Style withObfuscated(final boolean isObfuscated) {
        return new Style(isObfuscated ? this.value | OBFUSCATED_MASK : this.value & ~OBFUSCATED_MASK);
    }

    public Style withStyling(final ChatFormatting formatting, final boolean state) {
        if (isColor(formatting)) {
            return this.withColor(formatting);
        }

        return switch (formatting) {
            case BOLD -> this.withBold(state);
            case STRIKETHROUGH -> this.withStrikethrough(state);
            case UNDERLINE -> this.withUnderline(state);
            case ITALIC -> this.withItalic(state);
            case OBFUSCATED -> this.withObfuscated(state);
            default -> throw new IllegalArgumentException("Invalid fancy formatting: " + formatting.name().toLowerCase(Locale.ROOT));
        };
    }

    @Override
    public int hashCode() {
        return this.value;
    }

    @Override
    public boolean equals(final Object obj) {
        return this == obj || obj instanceof Style && this.value == ((Style) obj).value;
    }

    @Override
    public int compareTo(final @NotNull Style other) {
        if (this == other) {
            return 0;
        }
        return this.value - other.value;
    }

    private static boolean isColor(final ChatFormatting formatting) {
        return TextColor.fromLegacyFormat(formatting) != null;
    }

    private static int pack(final ChatFormatting color, final boolean isBold, final boolean isStrikethrough, final boolean isUnderline, final boolean isItalic, final boolean isObfuscated) {
        if (!isColor(color)) {
            throw new IllegalArgumentException("Invalid color formatting: " + color.name().toLowerCase(Locale.ROOT));
        }
        int value = color.ordinal();
        if (isObfuscated) value |= OBFUSCATED_MASK;
        if (isBold) value |= BOLD_MASK;
        if (isStrikethrough) value |= STRIKETHROUGH_MASK;
        if (isUnderline) value |= UNDERLINE_MASK;
        if (isItalic) value |= ITALIC_MASK;
        return value;
    }
}
