package net.rasanovum.candlelit.light;

import org.junit.jupiter.api.Test;
import net.rasanovum.candlelit.config.CandlelitConfig;
import static org.junit.jupiter.api.Assertions.*;
import net.rasanovum.candlelit.light.SunsetSampler.Color;

class LightmapSamplerTest {
    private static final LightTint BLACK = new LightTint(0, 0, 0);
    private static final LightTint MIDNIGHT = new LightTint(0.1f, 0.08f, 0.05f);
    @Test void testAbgr() {
        assertTint(LightmapSampler.decodeAbgr(0xFF3366CC), 0.8f, 0.4f, 0.2f);
        assertTint(LightmapSampler.decodeAbgr(0x013366CC), 0.8f, 0.4f, 0.2f);
        assertTrue(LightmapSampler.decodeAbgr(0x003366CC).equals(LightTint.WHITE));
        assertTrue(LightmapSampler.decodeAbgr(0xFF000000).equals(BLACK));
    }

    @Test void testLightmap() {
        assertTint(LightmapSampler.evaluateLightmap(BLACK, LightTint.WHITE, BLACK, BLACK, 0, 6, 1.0f,
                0.7f, 0.0f, 0.0f, 0.0f, 0.0f), 0.1f, 0.1f, 0.1f);
        assertTrue(LightmapSampler.evaluateLightmap(BLACK, LightTint.WHITE, BLACK, BLACK, 0, 0, 1.0f,
                1.0f, 0.0f, 0.0f, 0.0f, 0.0f).equals(BLACK));
        assertTint(LightmapSampler.evaluateLightmap(BLACK, LightTint.WHITE, BLACK, BLACK, 15, 0, 0.5f,
                1.0f, 0.0f, 0.0f, 0.0f, 0.0f), 0.45f, 0.45f, 0.45f);

        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, LightTint.WHITE, BLACK, BLACK, 0, 15, 1.0f,
                1.0f, 0.0f, 0.0f, 0.0f, 0.5f), 1.0f, 1.0f, 1.0f);

        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, LightTint.WHITE, BLACK, BLACK, 0, 15, 1.0f,
                0.0f, 0.0f, 0.0f, 0.0f, 0.0f), 0.1f, 0.08f, 0.05f);
        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, LightTint.WHITE, BLACK, BLACK, 0, 15, 1.0f,
                0.0f, 0.0f, 0.0f, 0.0f, 0.5f), 0.22195f, 0.17756f, 0.110975f);
        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, LightTint.WHITE, BLACK, BLACK, 0, 15, 1.0f,
                0.0f, 0.0f, 0.0f, 0.0f, 1.0f), 0.3439f, 0.27512f, 0.17195f);

        var sky = new LightTint(0.8f, 0.9f, 1.0f);
        var nightVision = new LightTint(0.6f, 0.1f, 0.8f);
        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, sky, nightVision, BLACK, 0, 15, 1.0f,
                0.05f, 0.6f, 0.0f, 0.0f, 0.0f), 0.4f, 0.125f, 0.53f);
        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, sky, BLACK, BLACK, 0, 15, 1.0f,
                0.0f, 0.0f, 1.0f, 0.0f, 0.0f), 0.07f, 0.048f, 0.03f);
        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, sky, BLACK, BLACK, 0, 15, 1.0f,
                0.0f, 0.0f, 1.0f, 0.04f, 0.0f), 0.03f, 0.008f, 0.0f);
        assertTrue(LightmapSampler.evaluateLightmap(MIDNIGHT, sky, BLACK, BLACK, 0, 15, 1.0f,
                0.0f, 0.0f, 0.0f, 0.1f, 1.0f).equals(BLACK));

        var blockTint = new LightTint(0.9f, 0.45f, 0.15f);
        assertTrue(LightmapSampler.evaluateLightmap(BLACK, BLACK, BLACK, blockTint, 0, 15, 0.6f,
                0.0f, 0.0f, 0.0f, 0.0f, 0.0f).equals(BLACK));
        assertTint(LightmapSampler.evaluateLightmap(BLACK, BLACK, BLACK, blockTint, 7, 15, 0.6f,
                0.0f, 0.0f, 0.0f, 0.0f, 0.0f), 0.09696615f, 0.04869846f, 0.01652f);
        assertTint(LightmapSampler.evaluateLightmap(BLACK, BLACK, BLACK, blockTint, 15, 15, 0.6f,
                0.0f, 0.0f, 0.0f, 0.0f, 0.0f), 0.594f, 0.567f, 0.549f);
        assertTint(LightmapSampler.evaluateLightmap(MIDNIGHT, sky, BLACK, blockTint, 15, 15, 0.6f,
                0.05f, 0.0f, 1.0f, 0.04f, 0.0f), 0.4738f, 0.3752f, 0.3494f);
    }

    @Test void testSunset() {
        var light = new LightTint(0.6f, 0.4f, 0.25f);
        assertTrue(SunsetSampler.applySunset(light, new Color(1.0f, 0.5f, 0.25f, 0.0f), 0, 15).equals(light));
        assertTrue(SunsetSampler.applySunset(light, new Color(0.001f, 0.0f, 0.0f, 1.0f), 0, 15).equals(light));
        var sunset = new Color(0.8f, 0.4f, 0.2f, 0.8f);
        assertTint(SunsetSampler.applySunset(light, sunset, 0, 15), 0.6f, 0.352f, 0.205f);
        assertTint(SunsetSampler.applySunset(light, sunset, 7, 15), 0.6f, 0.3744f, 0.226f);
        assertTrue(SunsetSampler.applySunset(light, sunset, 15, 15).equals(light));
        assertTrue(SunsetSampler.applySunset(light, sunset, 0, 0).equals(light));
        assertTint(SunsetSampler.applySunset(light, sunset, 0, 5), 0.6f, 0.384f, 0.235f);
        assertTint(SunsetSampler.applySunset(LightTint.WHITE, new Color(0.25f, 0.5f, 1.0f, 1.0f), 0, 15),
                0.775f, 0.85f, 1.0f);
    }

    @Test void testReadability() {
        assertTint(LightmapSampler.readable(BLACK), 0.4f, 0.4f, 0.4f);
        assertTint(LightmapSampler.readable(new LightTint(0.1f, 0.05f, 0.025f)), 0.4f, 0.2f, 0.1f);
        var bright = new LightTint(0.4f, 0.2f, 0.1f);
        assertTrue(LightmapSampler.readable(bright).equals(bright));
    }

    @Test void smootherSnapsAndInterpolates() {
        var smoother = new TintSmoother();
        Object world = new Object();
        assertEquals(BLACK, smoother.update(world, BLACK, 0));
        long tau = Math.round(CandlelitConfig.transitionSeconds * 1_000_000_000.0);
        assertTint(smoother.update(world, LightTint.WHITE, tau), 0.63212055f, 0.63212055f, 0.63212055f);
        assertEquals(MIDNIGHT, smoother.update(new Object(), MIDNIGHT, tau + 1_000_000L));
    }
    @Test void preservesAlphaAndPacksColor() {
        assertEquals(0x80402010, new LightTint(.5f, .25f, .125f).tintArgb(0x80808080));
        assertEquals(7, PlayerLightSampler.block((11 << 20) | (7 << 4)));
        assertEquals(11, PlayerLightSampler.sky((11 << 20) | (7 << 4)));
    }
    @Test void heldItemEmission() {
        assertEquals(15, ShaderCompat.emission(true, 0));
        assertEquals(14, ShaderCompat.emission(false, 14));
        assertEquals(0, ShaderCompat.emission(false, -1));
        assertEquals(15, ShaderCompat.emission(false, 20));
    }
    @Test void configurableBrightnessAndStrength() {
        float oldBrightness = CandlelitConfig.minBrightness;
        float oldStrength = CandlelitConfig.tintStrength;
        try {
            CandlelitConfig.minBrightness = .5f;
            assertTint(LightmapSampler.readable(MIDNIGHT), .5f, .4f, .25f);
            CandlelitConfig.minBrightness = -1;
            assertEquals(BLACK, LightmapSampler.readable(BLACK));
            CandlelitConfig.minBrightness = 2;
            assertEquals(LightTint.WHITE, LightmapSampler.readable(BLACK));
            CandlelitConfig.tintStrength = .5f;
            assertTint(PlayerLightSampler.applyStrength(MIDNIGHT), .55f, .54f, .525f);
            CandlelitConfig.tintStrength = 0;
            assertFalse(CandlelitConfig.tintEnabled());
            assertEquals(LightTint.WHITE, PlayerLightSampler.applyStrength(BLACK));
        } finally {
            CandlelitConfig.minBrightness = oldBrightness;
            CandlelitConfig.tintStrength = oldStrength;
        }
    }
    @Test void torchTransitionDependsOnElapsedTimeAcrossFrameRates() {
        var torch = new LightTint(0.95f, 0.72f, 0.45f);
        var world = new Object();
        for (int fps : new int[]{50, 289}) {
            var smoother = new TintSmoother();
            LightTint previous = smoother.update(world, MIDNIGHT, 0);
            for (int frame = 1; frame <= fps; frame++) {
                long now = frame * 1_000_000_000L / fps;
                LightTint actual = smoother.update(world, torch, now);
                assertTrue(actual.red() >= previous.red() && actual.red() <= torch.red());
                float weight = (float) (1 - Math.exp(-now / (CandlelitConfig.transitionSeconds * 1e9)));
                LightTint expected = MIDNIGHT.lerp(torch, weight);
                assertTint(actual, expected.red(), expected.green(), expected.blue());
                previous = actual;
            }
        }
    }

    @Test void instantTransition() {
        float old = CandlelitConfig.transitionSeconds;
        try {
            CandlelitConfig.transitionSeconds = 0;
            var smoother = new TintSmoother();
            Object world = new Object();
            smoother.update(world, BLACK, 1);
            assertEquals(LightTint.WHITE, smoother.update(world, LightTint.WHITE, 2));
        } finally { CandlelitConfig.transitionSeconds = old; }
    }
    private static void assertTint(LightTint actual, float red, float green, float blue) {
        assertEquals(red, actual.red(), 0.00001f);
        assertEquals(green, actual.green(), 0.00001f);
        assertEquals(blue, actual.blue(), 0.00001f);
    }
}
