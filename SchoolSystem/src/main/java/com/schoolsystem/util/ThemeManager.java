package com.schoolsystem.util;

import javafx.scene.Scene;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.prefs.Preferences;

public class ThemeManager {
    public enum Theme { LIGHT, DARK }
    private static Theme current = Theme.LIGHT;
    private static final List<Scene> scenes = new ArrayList<>();
    private static final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
    private static final String LIGHT = "/com/schoolsystem/css/styles.css";
    private static final String DARK  = "/com/schoolsystem/css/dark.css";

    public static void init() {
        current = "DARK".equals(prefs.get("theme","LIGHT")) ? Theme.DARK : Theme.LIGHT;
    }
    public static void register(Scene s) { scenes.add(s); apply(s); }
    public static void toggle() {
        current = (current == Theme.LIGHT) ? Theme.DARK : Theme.LIGHT;
        prefs.put("theme", current.name());
        scenes.forEach(ThemeManager::apply);
    }
    public static void apply(Scene s) {
        s.getStylesheets().clear();
        s.getStylesheets().add(Objects.requireNonNull(ThemeManager.class.getResource(LIGHT)).toExternalForm());
        if (current == Theme.DARK)
            s.getStylesheets().add(Objects.requireNonNull(ThemeManager.class.getResource(DARK)).toExternalForm());
    }
    public static boolean isDark() { return current == Theme.DARK; }
    public static Theme getTheme() { return current; }
}
