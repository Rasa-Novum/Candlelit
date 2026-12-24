package net.rasanovum.candlelit.light;

import net.minecraft.client.Minecraft;
import net.rasanovum.candlelit.config.CandlelitConfig;
//? if <26.1 {
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.LightTexture;
import net.rasanovum.candlelit.mixin.LightTextureAccessor;
//?} else {
/*import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3fc;
*///?}

final class LightmapSampler {

    private LightmapSampler() {
    }

    static LightGradient sampleGradient(Minecraft minecraft, int blockLight, int skyLight, SunsetSampler.Color sunset,
            LightGradient coloredLight) {
        if (minecraft.level == null) {
            return LightGradient.WHITE;
        }
        int clampedBlock = Math.max(0, Math.min(15, blockLight));
        int clampedSky = Math.max(0, Math.min(15, skyLight));

        //? if <26.1 {
        LightTexture texture = minecraft.gameRenderer.lightTexture();
        if (texture == null) {
            return LightGradient.WHITE;
        }
        NativeImage pixels = ((LightTextureAccessor) texture).candlelit$getLightPixels();
        if (pixels == null || pixels.getWidth() <= clampedBlock || pixels.getHeight() <= clampedSky) {
            return LightGradient.WHITE;
        }
        LightTint base = decodeAbgr(pixels.getPixelRGBA(clampedBlock, clampedSky));
        LightTint skyOnly = null;
        if (coloredLight != null && clampedBlock > 0 && CandlelitConfig.coloredLightEnabled()) {
            skyOnly = decodeAbgr(pixels.getPixelRGBA(0, clampedSky));
        }
        //?} else {
        /*LightmapRenderState state = state(minecraft);
        if (state == null || state.ambientColor == null || state.skyLightColor == null
                || state.nightVisionColor == null || state.blockLightTint == null) {
            return LightGradient.WHITE;
        }
        LightTint ambient = rgb(state.ambientColor);
        LightTint sky = rgb(state.skyLightColor);
        LightTint nightVision = rgb(state.nightVisionColor);
        LightTint blockTint = rgb(state.blockLightTint);
        LightTint base = evaluateLightmap(ambient, sky, nightVision,
                blockTint, clampedBlock, clampedSky, state.blockFactor, state.skyFactor,
                state.nightVisionEffectIntensity, state.bossOverlayWorldDarkening,
                state.darknessEffectScale, state.brightness);
        LightTint skyOnly = null;
        if (coloredLight != null && clampedBlock > 0 && CandlelitConfig.coloredLightEnabled()) {
            skyOnly = evaluateLightmap(ambient, sky, nightVision,
                    blockTint, 0, clampedSky, state.blockFactor, state.skyFactor,
                    state.nightVisionEffectIntensity, state.bossOverlayWorldDarkening,
                    state.darknessEffectScale, state.brightness);
        }
        *///?}

        if (skyOnly == null) {
            return LightGradient.uniform(SunsetSampler.applySunset(base, sunset, clampedBlock, clampedSky));
        }
        float strength = CandlelitConfig.coloredLightStrength();
        LightTint tl = SunsetSampler.applySunset(
                ColoredLightSampler.applyColoredLight(base, skyOnly, coloredLight.topLeft(), strength),
                sunset, clampedBlock, clampedSky);
        if (coloredLight.isUniform()) {
            return LightGradient.uniform(tl);
        }
        LightTint tr = SunsetSampler.applySunset(
                ColoredLightSampler.applyColoredLight(base, skyOnly, coloredLight.topRight(), strength),
                sunset, clampedBlock, clampedSky);
        LightTint bl = SunsetSampler.applySunset(
                ColoredLightSampler.applyColoredLight(base, skyOnly, coloredLight.bottomLeft(), strength),
                sunset, clampedBlock, clampedSky);
        LightTint br = SunsetSampler.applySunset(
                ColoredLightSampler.applyColoredLight(base, skyOnly, coloredLight.bottomRight(), strength),
                sunset, clampedBlock, clampedSky);
        return new LightGradient(tl, tr, bl, br);
    }

    //? if >=26.1 && <26.2 {
    /*private static LightmapRenderState state(Minecraft minecraft) {
        return minecraft.gameRenderer.getGameRenderState().lightmapRenderState;
    }
    *///?} elif >=26.2 {
    /*private static LightmapRenderState state(Minecraft minecraft) {
        return minecraft.gameRenderer.gameRenderState().lightmapRenderState;
    }
    *///?}

    //? if >=26.1 {
    /*private static LightTint rgb(Vector3fc color) {
        return new LightTint(color.x(), color.y(), color.z());
    }
    *///?}

    static LightTint decodeAbgr(int abgr) {
        if ((abgr >>> 24) == 0) {
            return LightTint.WHITE;
        }
        return new LightTint((abgr & 0xFF) / 255.0f, ((abgr >>> 8) & 0xFF) / 255.0f,
                ((abgr >>> 16) & 0xFF) / 255.0f);
    }

    // Vanilla lightmap fragment shader
    static LightTint evaluateLightmap(LightTint ambient, LightTint sky, LightTint nightVision,
            LightTint blockTint, int blockLight, int skyLight, float blockFactor, float skyFactor,
            float nightVisionFactor, float bossDarkening, float darknessScale, float brightness) {
        float skyLevel = clamp01(skyLight / 15.0f);
        float skyBrightness = (skyLevel / (4.0f - 3.0f * skyLevel)) * skyFactor;
        float blockLevel = clamp01(blockLight / 15.0f);
        float blockBrightness = (blockLevel / (4.0f - 3.0f * blockLevel)) * blockFactor;
        float parabola = 2.0f * blockLevel - 1.0f;
        float mixToWhite = 0.9f * parabola * parabola;
        float blockRed = blockTint.red() + (1.0f - blockTint.red()) * mixToWhite;
        float blockGreen = blockTint.green() + (1.0f - blockTint.green()) * mixToWhite;
        float blockBlue = blockTint.blue() + (1.0f - blockTint.blue()) * mixToWhite;
        float red = Math.max(ambient.red(), nightVision.red() * nightVisionFactor) + sky.red() * skyBrightness
                + blockRed * blockBrightness;
        float green = Math.max(ambient.green(), nightVision.green() * nightVisionFactor) + sky.green() * skyBrightness
                + blockGreen * blockBrightness;
        float blue = Math.max(ambient.blue(), nightVision.blue() * nightVisionFactor) + sky.blue() * skyBrightness
                + blockBlue * blockBrightness;

        red = clamp01(red + (red * 0.7f - red) * bossDarkening - darknessScale);
        green = clamp01(green + (green * 0.6f - green) * bossDarkening - darknessScale);
        blue = clamp01(blue + (blue * 0.6f - blue) * bossDarkening - darknessScale);

        float maxComponent = Math.max(red, Math.max(green, blue));
        if (maxComponent > 0.0f) {
            float inverted = 1.0f - maxComponent;
            float gammaFactor = (1.0f - inverted * inverted * inverted * inverted) / maxComponent;
            red = clamp01(red + (red * gammaFactor - red) * brightness);
            green = clamp01(green + (green * gammaFactor - green) * brightness);
            blue = clamp01(blue + (blue * gammaFactor - blue) * brightness);
        }
        return new LightTint(red, green, blue);
    }

    static LightTint readable(LightTint tint) {
        float minimum = CandlelitConfig.brightness();
        float peak = Math.max(tint.red(), Math.max(tint.green(), tint.blue()));
        if (peak >= minimum) return tint;
        if (peak <= 0.0f) return new LightTint(minimum, minimum, minimum);
        float scale = minimum / peak;
        return new LightTint(tint.red() * scale, tint.green() * scale, tint.blue() * scale);
    }

    static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
