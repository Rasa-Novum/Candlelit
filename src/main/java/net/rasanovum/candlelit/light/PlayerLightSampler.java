package net.rasanovum.candlelit.light;

import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.rasanovum.candlelit.config.CandlelitConfig;

public final class PlayerLightSampler {
    private static final TintSmoother TL_SMOOTHER = new TintSmoother();
    private static final TintSmoother TR_SMOOTHER = new TintSmoother();
    private static final TintSmoother BL_SMOOTHER = new TintSmoother();
    private static final TintSmoother BR_SMOOTHER = new TintSmoother();
    private PlayerLightSampler() {}
    public static LightTint sample(Minecraft mc, float partialTick) {
        return sampleGradient(mc, partialTick).average();
    }
    public static LightGradient sampleGradient(Minecraft mc, float partialTick) {
        var level = mc.level;
        var player = mc.player;
        long now = System.nanoTime();
        if (!CandlelitConfig.tintEnabled() || level == null || player == null) {
            ColoredLightSampler.clearCache();
            return smooth(null, LightGradient.WHITE, now);
        }
        var eye = player.getEyePosition(partialTick);
        BlockPos pos = new BlockPos((int)Math.floor(eye.x), (int)Math.floor(eye.y), (int)Math.floor(eye.z));
        boolean hasSky = level.dimensionType().hasSkyLight();
        int block = level.getBrightness(LightLayer.BLOCK, pos);
        int sky = hasSky ? level.getBrightness(LightLayer.SKY, pos) : 0;
        int entity = safeLight(() -> mc.getEntityRenderDispatcher().getPackedLightCoords(player, partialTick));
        int world = safeLight(() ->
                //? if <26.1 {
                LevelRenderer.getLightColor(level, pos)
                //?} elif <26.2 {
                /*LevelRenderer.getLightCoords(level, pos)
                *///?} else {
                /*net.minecraft.util.LightCoordsUtil.getLightCoords(level, pos)
                *///?}
        );
        block = Math.max(block, Math.max(block(entity), block(world)));
        if (hasSky) sky = Math.max(sky, Math.max(sky(entity), sky(world)));
        if (ShaderCompat.active()) block = Math.max(block, ShaderCompat.heldItemLight(player));
        LightGradient coloredLight = ColoredLightSampler.sample(level, player, eye, pos, block, partialTick, now);
        LightGradient raw = LightmapSampler.sampleGradient(mc, block, sky,
                CandlelitConfig.sunsetTint ? SunsetSampler.sample(level, eye) : null, coloredLight);
        LightTint tl = applyStrength(LightmapSampler.readable(raw.topLeft()));
        if (raw.isUniform()) {
            return smooth(level, LightGradient.uniform(tl), now);
        }
        LightTint tr = applyStrength(LightmapSampler.readable(raw.topRight()));
        LightTint bl = applyStrength(LightmapSampler.readable(raw.bottomLeft()));
        LightTint br = applyStrength(LightmapSampler.readable(raw.bottomRight()));
        return smooth(level, new LightGradient(tl, tr, bl, br), now);
    }
    private static LightGradient smooth(Object world, LightGradient target, long now) {
        return new LightGradient(
                TL_SMOOTHER.update(world, target.topLeft(), now),
                TR_SMOOTHER.update(world, target.topRight(), now),
                BL_SMOOTHER.update(world, target.bottomLeft(), now),
                BR_SMOOTHER.update(world, target.bottomRight(), now));
    }
    private static int safeLight(IntSupplier supplier) {
        try { return supplier.getAsInt(); }
        catch (RuntimeException | LinkageError ignored) { return 0; }
    }
    static LightTint applyStrength(LightTint tint) { return LightTint.WHITE.lerp(tint, CandlelitConfig.strength()); }
    static int block(int packed) { return (packed >>> 4) & 15; }
    static int sky(int packed) { return (packed >>> 20) & 15; }
}
