package net.rasanovum.candlelit.light;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
//? if <26.1 {
import net.minecraft.client.renderer.DimensionSpecialEffects;
//?} else {
/*import net.minecraft.world.attribute.EnvironmentAttributes;
*///?}

final class SunsetSampler {
    record Color(float red, float green, float blue, float alpha) {}
    static Color sample(ClientLevel level, Vec3 position) {
        if (level == null || !level.dimensionType().hasSkyLight()) return null;
        float rain = 1 - level.getRainLevel(1);
        //? if <26.1 {
        DimensionSpecialEffects effects = level.effects();
        float[] sunrise = effects.getSunriseColor(level.getTimeOfDay(1), 1);
        return sunrise == null ? null : new Color(sunrise[0], sunrise[1], sunrise[2], sunrise[3] * rain);
        //?} elif <26.3 {
        /*var color = level.environmentAttributes().getValue(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, position);
        return new Color(((color >>> 16) & 255) / 255f, ((color >>> 8) & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f * rain);
        *///?} else {
        /*var color = level.environmentAttributes().getValue(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, position);
        return new Color(color.x(), color.y(), color.z(), color.w() * rain);
        *///?}
    }
    static LightTint applySunset(LightTint light, Color sunset, int blockLight, int skyLight) {
        if (sunset == null || sunset.alpha() <= 0.0f) {
            return light;
        }
        float sunsetMax = Math.max(sunset.red(), Math.max(sunset.green(), sunset.blue()));
        if (sunsetMax <= 0.001f) {
            return light;
        }

        float strength = sunset.alpha() * 0.30f * (1.0f - LightmapSampler.clamp01(blockLight / 15.0f))
                * LightmapSampler.clamp01(skyLight / 15.0f);
        return new LightTint(
                LightmapSampler.clamp01(light.red() * (1.0f + (sunset.red() / sunsetMax - 1.0f) * strength)),
                LightmapSampler.clamp01(light.green() * (1.0f + (sunset.green() / sunsetMax - 1.0f) * strength)),
                LightmapSampler.clamp01(light.blue() * (1.0f + (sunset.blue() / sunsetMax - 1.0f) * strength)));
    }
}
