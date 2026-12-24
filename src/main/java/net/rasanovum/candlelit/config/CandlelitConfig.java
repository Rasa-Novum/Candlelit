package net.rasanovum.candlelit.config;

import java.util.ArrayList;
import java.util.List;
import eu.midnightdust.lib.config.MidnightConfig;

public final class CandlelitConfig extends MidnightConfig {
    @Entry
    public static boolean enabled = true;
    @Entry(min = 0, max = 1, isSlider = true, precision = 10)
    public static float minBrightness = 0.4f;
    @Entry(min = 0, max = 1, isSlider = true, precision = 10)
    public static float tintStrength = 1.0f;
    @Entry
    public static boolean enableOverlay = true;
    @Entry
    public static boolean sunsetTint = true;
    @Entry
    public static boolean coloredLightTint = true;
    @Entry(min = 0, max = 1, isSlider = true, precision = 10)
    public static float coloredLightStrength = 0.5f;
    //? if >=26.1 {
    /*@Entry
    public static boolean directionalLightTint = true;
    *///?}
    @Entry(min = 0, max = 1, isSlider = true, precision = 10)
    public static float transitionSeconds = 0.1f;
    @Entry
    public static List<String> excludedScreens = new ArrayList<>();

    public static boolean tintEnabled() { return enabled && strength() > 0; }
    public static float strength() { return clamp01(tintStrength); }
    public static float brightness() { return clamp01(minBrightness); }
    public static boolean coloredLightEnabled() { return coloredLightTint && coloredLightStrength() > 0; }
    public static float coloredLightStrength() { return clamp01(coloredLightStrength); }
    public static boolean directionalLightEnabled() {
        //? if >=26.1 {
        /*return coloredLightEnabled() && directionalLightTint;
        *///?} else {
        return false;
        //?}
    }
    private static float clamp01(float value) { return Math.max(0, Math.min(1, value)); }

    public static void initialize() {
        MidnightConfig.init("candlelit", CandlelitConfig.class);
    }
}
