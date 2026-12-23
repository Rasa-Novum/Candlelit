package net.rasanovum.candlelit.light;

import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.rasanovum.candlelit.config.CandlelitConfig;

public final class PlayerLightSampler {
    private static final TintSmoother SMOOTHER = new TintSmoother();
    private PlayerLightSampler() {}
    public static LightTint sample(Minecraft mc, float partialTick) {
        var level = mc.level;
        var player = mc.player;
        if (!CandlelitConfig.tintEnabled() || level == null || player == null) return SMOOTHER.update(null, LightTint.WHITE, System.nanoTime());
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
        long now = System.nanoTime();
        LightTint coloredLight = ColoredLightSampler.sample(level, player, eye, pos, block, now);
        LightTint tint = LightmapSampler.readable(LightmapSampler.sample(mc, block, sky,
                CandlelitConfig.sunsetTint ? SunsetSampler.sample(level, eye) : null, coloredLight));
        return SMOOTHER.update(level, applyStrength(tint), now);
    }
    private static int safeLight(IntSupplier supplier) {
        try { return supplier.getAsInt(); }
        catch (RuntimeException | LinkageError ignored) { return 0; }
    }
    static LightTint applyStrength(LightTint tint) { return LightTint.WHITE.lerp(tint, CandlelitConfig.strength()); }
    static int block(int packed) { return (packed >>> 4) & 15; }
    static int sky(int packed) { return (packed >>> 20) & 15; }
}
