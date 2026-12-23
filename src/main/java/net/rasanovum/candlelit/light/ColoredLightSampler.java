package net.rasanovum.candlelit.light;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.rasanovum.candlelit.config.CandlelitConfig;

final class ColoredLightSampler {
    private static final int RADIUS_XZ = 8;
    private static final int RADIUS_Y = 5;
    private static final long RESCAN_INTERVAL_NS = 100_000_000L;

    static final LightTint WARM_LIGHT = new LightTint(1.0f, 0.72f, 0.40f);
    static final LightTint LAVA_LIGHT = new LightTint(1.0f, 0.48f, 0.16f);
    static final LightTint SOUL_LIGHT = new LightTint(0.35f, 0.85f, 1.0f);
    static final LightTint COPPER_FLAME = new LightTint(0.38f, 0.95f, 0.65f);
    static final LightTint COPPER_BULB = new LightTint(1.0f, 0.65f, 0.30f);
    static final LightTint REDSTONE_LIGHT = new LightTint(1.0f, 0.28f, 0.22f);
    static final LightTint AQUA_LIGHT = new LightTint(0.62f, 0.92f, 1.0f);
    static final LightTint SEA_GREEN_LIGHT = new LightTint(0.65f, 0.95f, 0.80f);
    static final LightTint OCHRE_LIGHT = new LightTint(1.0f, 0.90f, 0.62f);
    static final LightTint VERDANT_LIGHT = new LightTint(0.58f, 1.0f, 0.68f);
    static final LightTint PEARLESCENT_LIGHT = new LightTint(0.95f, 0.70f, 1.0f);
    static final LightTint PURPLE_LIGHT = new LightTint(0.76f, 0.42f, 1.0f);
    static final LightTint NEUTRAL_WHITE = new LightTint(0.95f, 0.97f, 1.0f);

    private static Object lastLevel;
    private static int lastX;
    private static int lastY;
    private static int lastZ;
    private static long lastSampleNs;
    private static LightTint cachedTint;

    private ColoredLightSampler() {}

    static LightTint sample(ClientLevel level, Player player, Vec3 eye, BlockPos eyePos, int blockLight, long now) {
        if (!CandlelitConfig.coloredLightEnabled() || level == null || blockLight <= 0) {
            return null;
        }
        int cx = eyePos.getX();
        int cy = eyePos.getY();
        int cz = eyePos.getZ();
        if (lastLevel == level && lastX == cx && lastY == cy && lastZ == cz
                && now >= lastSampleNs && (now - lastSampleNs) < RESCAN_INTERVAL_NS) {
            return cachedTint;
        }

        float sumR = 0.0f;
        float sumG = 0.0f;
        float sumB = 0.0f;
        float totalWeight = 0.0f;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -RADIUS_Y; dy <= RADIUS_Y; dy++) {
            int y = cy + dy;
            for (int dz = -RADIUS_XZ; dz <= RADIUS_XZ; dz++) {
                int z = cz + dz;
                for (int dx = -RADIUS_XZ; dx <= RADIUS_XZ; dx++) {
                    int x = cx + dx;
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    int emission = state.getLightEmission();
                    if (emission <= 0) continue;

                    float rx = (x + 0.5f) - (float) eye.x;
                    float ry = (y + 0.5f) - (float) eye.y;
                    float rz = (z + 0.5f) - (float) eye.z;
                    float distSq = rx * rx + ry * ry + rz * rz;
                    if (distSq > (float) (emission * emission)) continue;

                    LightTint color = colorForBlock(state, level, cursor);
                    float w = weight(emission, distSq);
                    sumR += color.red() * w;
                    sumG += color.green() * w;
                    sumB += color.blue() * w;
                    totalWeight += w;
                }
            }
        }

        if (player != null && ShaderCompat.active()) {
            for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
                int emission = ShaderCompat.itemLight(stack);
                if (emission <= 0) continue;
                LightTint color = colorForHeldItem(stack);
                float w = weight(emission, 0.25f);
                sumR += color.red() * w;
                sumG += color.green() * w;
                sumB += color.blue() * w;
                totalWeight += w;
            }
        }

        LightTint result = totalWeight > 0.0f
                ? normalizePeak(sumR / totalWeight, sumG / totalWeight, sumB / totalWeight)
                : null;
        lastLevel = level;
        lastX = cx;
        lastY = cy;
        lastZ = cz;
        lastSampleNs = now;
        cachedTint = result;
        return result;
    }

    private static LightTint colorForBlock(BlockState state, ClientLevel level, BlockPos pos) {
        int mapRgb = 0;
        try {
            mapRgb = state.getMapColor(level, pos).col;
        } catch (RuntimeException ignored) {}
        return colorForId(state.getBlock().getDescriptionId(), mapRgb);
    }

    private static LightTint colorForHeldItem(ItemStack stack) {
        if (stack.is(Items.LAVA_BUCKET)) return LAVA_LIGHT;
        if (stack.getItem() instanceof BlockItem blockItem) {
            return colorForId(blockItem.getBlock().getDescriptionId(), 0);
        }
        return WARM_LIGHT;
    }

    static LightTint colorForId(String descriptionId, int fallbackRgb) {
        String name = descriptionId == null ? "" : descriptionId;
        int dot = name.lastIndexOf('.');
        if (dot >= 0 && dot + 1 < name.length()) {
            name = name.substring(dot + 1);
        }
        if (name.contains("soul_")) return SOUL_LIGHT;
        if (name.contains("copper_torch") || name.contains("copper_wall_torch")
                || name.contains("copper_lantern") || name.contains("copper_fire")) return COPPER_FLAME;
        if (name.contains("copper_bulb")) return COPPER_BULB;
        if (name.contains("redstone_lamp")) return WARM_LIGHT;
        if (name.contains("redstone")) return REDSTONE_LIGHT;
        if (name.contains("sea_lantern") || name.contains("conduit")) return AQUA_LIGHT;
        if (name.contains("sea_pickle") || name.contains("glow_lichen")) return SEA_GREEN_LIGHT;
        if (name.contains("ochre_froglight")) return OCHRE_LIGHT;
        if (name.contains("verdant_froglight")) return VERDANT_LIGHT;
        if (name.contains("pearlescent_froglight")) return PEARLESCENT_LIGHT;
        if (name.contains("amethyst") || name.contains("crying_obsidian") || name.contains("respawn_anchor")
                || name.contains("nether_portal") || name.contains("ender_chest") || name.contains("enchanting_table")) {
            return PURPLE_LIGHT;
        }
        if (name.contains("end_rod") || name.contains("beacon")) return NEUTRAL_WHITE;
        if (name.contains("lava") || name.contains("magma")) return LAVA_LIGHT;
        if (name.equals("candle")) return WARM_LIGHT;
        if (name.contains("torch") || name.contains("lantern") || name.contains("campfire")
                || name.contains("fire") || name.contains("glowstone") || name.contains("shroomlight")
                || name.contains("jack_o_lantern") || name.contains("furnace") || name.contains("smoker")
                || name.contains("cave_vines") || name.contains("brewing_stand")) {
            return WARM_LIGHT;
        }
        if (fallbackRgb != 0) {
            LightTint fromMap = fromRgb(fallbackRgb);
            if (fromMap != null) return fromMap;
        }
        return WARM_LIGHT;
    }

    static LightTint fromRgb(int rgb) {
        float r = ((rgb >>> 16) & 0xFF) / 255.0f;
        float g = ((rgb >>> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        float max = Math.max(r, Math.max(g, b));
        if (max <= 0.05f) return null;
        return normalizePeak(r, g, b);
    }

    static float weight(int emission, float distSq) {
        return (emission / 15.0f) / (Math.max(distSq, 0.25f) + 1.0f);
    }

    static LightTint normalizePeak(float r, float g, float b) {
        float peak = Math.max(r, Math.max(g, b));
        if (peak <= 0.0001f) return WARM_LIGHT;
        return new LightTint(
                LightmapSampler.clamp01(r / peak),
                LightmapSampler.clamp01(g / peak),
                LightmapSampler.clamp01(b / peak));
    }

    static LightTint applyColoredLight(LightTint light, LightTint skyOnly, LightTint sourceColor, float strength) {
        if (sourceColor == null || strength <= 0.0f) return light;
        float totalPeak = Math.max(light.red(), Math.max(light.green(), light.blue()));
        if (totalPeak <= 0.001f) return light;
        float skyPeak = skyOnly == null ? 0.0f : Math.max(skyOnly.red(), Math.max(skyOnly.green(), skyOnly.blue()));
        float blockShare = LightmapSampler.clamp01((totalPeak - skyPeak) / totalPeak);
        float blend = blockShare * LightmapSampler.clamp01(strength);
        if (blend <= 0.0f) return light;
        LightTint colored = new LightTint(
                sourceColor.red() * totalPeak,
                sourceColor.green() * totalPeak,
                sourceColor.blue() * totalPeak);
        return light.lerp(colored, blend);
    }
}
