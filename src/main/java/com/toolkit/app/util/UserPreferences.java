package com.toolkit.app.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class UserPreferences {

    private static final Logger log = LoggerFactory.getLogger(UserPreferences.class);

    public static final String KEY_CONFIG_DIR = "lite-toolkit.config-dir";
    public static final String KEY_THEME       = "lite-toolkit.theme";
    public static final String KEY_FONT_SIZE   = "lite-toolkit.fontsize";
    public static final String KEY_ACCENT      = "lite-toolkit.accent";

    private static final String DEFAULT_DIR_NAME = ".lite-toolkit";
    private static final String FILE_NAME        = "user.properties";

    private static final Properties props = new Properties();

    private static volatile Path currentDir = defaultDir();

    static {
        load();
    }

    private static Path defaultDir() {
        return Paths.get(System.getProperty("user.home"), DEFAULT_DIR_NAME);
    }

    private static void load() {
        Path file = currentDir.resolve(FILE_NAME);
        if (!Files.exists(file)) {
            return;
        }
        try (InputStream in = Files.newInputStream(file)) {
            props.load(in);
            log.info("Loaded preferences from {}", file);
            String savedDir = props.getProperty(KEY_CONFIG_DIR);
            if (savedDir != null && !savedDir.isBlank()) {
                Path candidate = normalize(savedDir);
                if (candidate != null && Files.isDirectory(candidate)) {
                    currentDir = candidate;
                    log.info("Config dir (from file): {}", candidate);
                }
            }
        } catch (IOException e) {
            log.warn("Failed to load preferences from {}", file, e);
        }
    }

    private static void save() {
        Path dir = currentDir;
        Path file = dir.resolve(FILE_NAME);
        try {
            Files.createDirectories(dir);
            try (OutputStream out = Files.newOutputStream(file)) {
                props.store(out, "Lite Toolkit User Preferences");
            }
        } catch (IOException e) {
            log.warn("Failed to save preferences to {}", file, e);
        }
    }

    private static Path normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Paths.get(raw).toAbsolutePath().normalize();
        } catch (InvalidPathException e) {
            return null;
        }
    }

    public static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public static void put(String key, String value) {
        props.setProperty(key, value);
        save();
    }

    public static Path getConfigDir() {
        return currentDir;
    }

    public static String getConfigDirString() {
        return currentDir.toString();
    }

    /**
     * Switch the directory that stores the preferences file.
     * Current in-memory state is mirrored to both the old and new locations,
     * so a subsequent app launch can recover the new path from the old file
     * if the new one becomes unavailable.
     *
     * @return {@code true} if the path is valid (and either matches the
     *         current dir or the switch succeeded); {@code false} otherwise.
     */
    public static boolean setConfigDir(String rawPath) {
        Path newDir = normalize(rawPath);
        if (newDir == null) {
            return false;
        }
        if (newDir.equals(currentDir)) {
            return true;
        }
        Path oldDir = currentDir;
        props.setProperty(KEY_CONFIG_DIR, newDir.toString());
        // Sync to old location first so it knows about the new path.
        currentDir = oldDir;
        save();
        // Then write to the new location.
        currentDir = newDir;
        save();
        log.info("Config dir changed: {} -> {}", oldDir, newDir);
        return true;
    }

    public static void resetConfigDir() {
        Path defaultPath = defaultDir();
        if (defaultPath.equals(currentDir)) {
            return;
        }
        Path oldDir = currentDir;
        props.setProperty(KEY_CONFIG_DIR, defaultPath.toString());
        currentDir = oldDir;
        save();
        currentDir = defaultPath;
        save();
        log.info("Config dir reset to default: {}", defaultPath);
    }
}
