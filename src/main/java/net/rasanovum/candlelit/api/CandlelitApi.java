package net.rasanovum.candlelit.api;

import java.util.Set;
import net.rasanovum.candlelit.config.CandlelitConfig;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.rasanovum.candlelit.light.LightTint;
import net.rasanovum.candlelit.light.PlayerLightSampler;

public final class CandlelitApi {
    private static final Set<Class<?>> CLASSES = ConcurrentHashMap.newKeySet();
    private static final Set<String> NAMES = ConcurrentHashMap.newKeySet();
    private CandlelitApi() {}
    public static LightTint samplePlayerTint() { return PlayerLightSampler.sample(Minecraft.getInstance(), 1); }
    public static void excludeScreen(Class<?> type) { CLASSES.add(type); }
    public static void excludeScreenClassName(String name) { NAMES.add(name); }
    public static void registerMetadata(Object value) {
        if (value instanceof Iterable<?> names) {
            for (Object name : names) if (name instanceof String fqcn) excludeScreenClassName(fqcn);
        }
    }
    public static boolean isExcluded(Screen screen) {
        return screen == null || matches(screen.getClass());
    }
    static boolean matches(Class<?> type) {
        if (ScreenExclusions.matchesVanilla(type)) return true;
        for (Class<?> excluded : CLASSES) if (excluded.isAssignableFrom(type)) return true;
        if (CandlelitConfig.excludedScreens != null) {
            for (String pattern : CandlelitConfig.excludedScreens) if (matchesPattern(type, pattern)) return true;
        }
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            String name = c.getName();
            if (NAMES.contains(name) || ScreenExclusions.matchesName(name)) return true;
        }
        return false;
    }
    static boolean matchesPattern(Class<?> type, String pattern) {
        if (pattern == null) return false;
        String name = pattern.trim();
        return name.equals(type.getName()) || name.equals(type.getSimpleName())
                || name.endsWith(".*") && type.getName().startsWith(name.substring(0, name.length() - 1));
    }
}

