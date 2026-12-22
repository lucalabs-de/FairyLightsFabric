package de.lucalabs.fairylights.main.config;

import de.lucalabs.fairylights.Constants;
import de.lucalabs.fairylights.platform.Services;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** The settings in {@code config/fairylights.properties}. */
public final class FairyLightsConfig {
    private static final String JINGLES_ENABLED = "christmas_jingles";
    private static final String JINGLES_AMPLITUDE = "jingles_amplitude";

    private static final FairyLightsConfig INSTANCE = load(Services.PLATFORM.getConfigDirectory().resolve("fairylights.properties"));

    private final boolean jinglesEnabled;
    private final int jingleAmplitude;

    private FairyLightsConfig(final Properties properties) {
        this.jinglesEnabled = Boolean.parseBoolean(properties.getProperty(JINGLES_ENABLED));
        this.jingleAmplitude = Math.max(1, Integer.parseInt(properties.getProperty(JINGLES_AMPLITUDE).trim()));
    }

    /** If true, jingles play on their own around Christmas and on Halloween. */
    public static boolean areJinglesEnabled() {
        return INSTANCE.jinglesEnabled;
    }

    /** The distance in blocks from which jingles can be heard. */
    public static int getJingleAmplitude() {
        return INSTANCE.jingleAmplitude;
    }

    private static Properties defaults() {
        final Properties defaults = new Properties();
        defaults.setProperty(JINGLES_ENABLED, "true");
        defaults.setProperty(JINGLES_AMPLITUDE, "40");
        return defaults;
    }

    private static FairyLightsConfig load(final Path file) {
        final Properties properties = defaults();
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    properties.load(reader);
                }
            } else {
                Files.createDirectories(file.getParent());
                try (Writer writer = Files.newBufferedWriter(file)) {
                    properties.store(writer, "christmas_jingles: jingles play on their own at Christmas and Halloween; jingles_amplitude: the distance they are heard from, in blocks");
                }
            }
            return new FairyLightsConfig(properties);
        } catch (final IOException | IllegalArgumentException e) {
            Constants.LOG.error("Could not read {}, using the default settings", file, e);
            return new FairyLightsConfig(defaults());
        }
    }
}
