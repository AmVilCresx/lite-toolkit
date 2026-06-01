package com.toolkit.app.util;

import javafx.scene.text.Font;

public class FontAwesome {

    private static Font font14;
    private static boolean loaded = false;
    private static final String PATH = "/fontawesome/otfs/Font Awesome 6 Free-Solid-900.otf";

    public static void load() {
        if (loaded) return;
        try {
            font14 = Font.loadFont(FontAwesome.class.getResourceAsStream(PATH), 14);
            loaded = true;
        } catch (Exception e) {
            System.err.println("FontAwesome load failed: " + e.getMessage());
        }
    }

    public static Font font() {
        if (!loaded) load();
        return font14;
    }

    public static final String SUN  = "\uf185";
    public static final String MOON = "\uf186";
}
