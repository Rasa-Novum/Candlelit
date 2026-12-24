package net.rasanovum.candlelit.light;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.rasanovum.candlelit.config.CandlelitConfig;

final class ColoredLightSampler {
    private static final int RADIUS_XZ = 8;
    private static final int RADIUS_Y = 5;
    private static final long RESCAN_INTERVAL_NS = 100_000_000L;
    private static final long MIN_MOVE_INTERVAL_NS = 50_000_000L;
    private static final int MAX_CANDIDATES = 24;
    private static final float SINGLE_WALL_ATTENUATION = 0.15f;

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

    private static final Map<Block, LightTint> BLOCK_COLORS = new IdentityHashMap<>();
    private static final int[] CAND_X = new int[MAX_CANDIDATES];
    private static final int[] CAND_Y = new int[MAX_CANDIDATES];
    private static final int[] CAND_Z = new int[MAX_CANDIDATES];
    private static final float[] CAND_WEIGHT = new float[MAX_CANDIDATES];
    private static final LightTint[] CAND_COLOR = new LightTint[MAX_CANDIDATES];
    private static final float[] VIS_DX = new float[MAX_CANDIDATES];
    private static final float[] VIS_DY = new float[MAX_CANDIDATES];
    private static final float[] VIS_DZ = new float[MAX_CANDIDATES];
    private static final float[] VIS_WEIGHT = new float[MAX_CANDIDATES];
    private static final LightTint[] VIS_COLOR = new LightTint[MAX_CANDIDATES];
    private static final BlockPos.MutableBlockPos SCAN_POS = new BlockPos.MutableBlockPos();
    private static final BlockPos.MutableBlockPos RAY_POS = new BlockPos.MutableBlockPos();

    private static Object lastLevel;
    private static int lastX;
    private static int lastY;
    private static int lastZ;
    private static long lastSampleNs;
    private static int visibleCount;

    @FunctionalInterface
    interface OcclusionPredicate {
        boolean isOccluding(int x, int y, int z);
    }

    private ColoredLightSampler() {}

    static void clearCache() {
        lastLevel = null;
        lastSampleNs = 0L;
        visibleCount = 0;
        java.util.Arrays.fill(CAND_COLOR, null);
        java.util.Arrays.fill(VIS_COLOR, null);
    }

    static LightGradient sample(ClientLevel level, Player player, Vec3 eye, BlockPos eyePos, int blockLight,
            float partialTick, long now) {
        if (!CandlelitConfig.coloredLightEnabled() || level == null) {
            if (lastLevel != null) clearCache();
            return null;
        }
        if (blockLight <= 0) {
            lastSampleNs = 0L;
            visibleCount = 0;
            return null;
        }
        int cx = eyePos.getX();
        int cy = eyePos.getY();
        int cz = eyePos.getZ();
        boolean needsScan = true;
        if (lastLevel == level && now >= lastSampleNs) {
            long elapsed = now - lastSampleNs;
            boolean samePos = lastX == cx && lastY == cy && lastZ == cz;
            if (elapsed < (samePos ? RESCAN_INTERVAL_NS : MIN_MOVE_INTERVAL_NS)) {
                needsScan = false;
            }
        }

        if (needsScan) {
            scanWorld(level, eye, cx, cy, cz);
            lastLevel = level;
            lastX = cx;
            lastY = cy;
            lastZ = cz;
            lastSampleNs = now;
        }

        LightTint heldColor = null;
        float heldWeight = 0.0f;
        if (player != null && ShaderCompat.active()) {
            float hr = 0.0f, hg = 0.0f, hb = 0.0f;
            ItemStack main = player.getMainHandItem();
            int mainEmission = ShaderCompat.itemLight(main);
            if (mainEmission > 0) {
                LightTint c = colorForHeldItem(main);
                float w = weight(mainEmission, 0.25f);
                hr += c.red() * w;
                hg += c.green() * w;
                hb += c.blue() * w;
                heldWeight += w;
            }
            ItemStack off = player.getOffhandItem();
            int offEmission = ShaderCompat.itemLight(off);
            if (offEmission > 0) {
                LightTint c = colorForHeldItem(off);
                float w = weight(offEmission, 0.25f);
                hr += c.red() * w;
                hg += c.green() * w;
                hb += c.blue() * w;
                heldWeight += w;
            }
            if (heldWeight > 0.0f) {
                heldColor = normalizePeak(hr / heldWeight, hg / heldWeight, hb / heldWeight);
            }
        }

        boolean directional = CandlelitConfig.directionalLightEnabled();
        float yawDeg = player != null ? player.getViewYRot(partialTick) : 0.0f;
        float pitchDeg = player != null ? player.getViewXRot(partialTick) : 0.0f;
        return projectDirectional(VIS_DX, VIS_DY, VIS_DZ, VIS_WEIGHT, VIS_COLOR, visibleCount,
                yawDeg, pitchDeg, directional, heldColor, heldWeight);
    }

    private static void scanWorld(ClientLevel level, Vec3 eye, int cx, int cy, int cz) {
        float eyeX = (float) eye.x;
        float eyeY = (float) eye.y;
        float eyeZ = (float) eye.z;

        int count = 0;
        int minIdx = 0;
        float minWeight = Float.MAX_VALUE;

        for (int dy = -RADIUS_Y; dy <= RADIUS_Y; dy++) {
            int y = cy + dy;
            for (int dz = -RADIUS_XZ; dz <= RADIUS_XZ; dz++) {
                int z = cz + dz;
                for (int dx = -RADIUS_XZ; dx <= RADIUS_XZ; dx++) {
                    int x = cx + dx;
                    SCAN_POS.set(x, y, z);
                    BlockState state = level.getBlockState(SCAN_POS);
                    int emission = state.getLightEmission();
                    if (emission <= 0) continue;

                    float rx = (x + 0.5f) - eyeX;
                    float ry = (y + 0.5f) - eyeY;
                    float rz = (z + 0.5f) - eyeZ;
                    float distSq = rx * rx + ry * ry + rz * rz;
                    if (distSq > (float) (emission * emission)) continue;

                    float w = weight(emission, distSq);
                    if (count < MAX_CANDIDATES) {
                        CAND_X[count] = x;
                        CAND_Y[count] = y;
                        CAND_Z[count] = z;
                        CAND_WEIGHT[count] = w;
                        CAND_COLOR[count] = colorForBlock(state, level, SCAN_POS);
                        if (w < minWeight) {
                            minWeight = w;
                            minIdx = count;
                        }
                        count++;
                    } else if (w > minWeight) {
                        CAND_X[minIdx] = x;
                        CAND_Y[minIdx] = y;
                        CAND_Z[minIdx] = z;
                        CAND_WEIGHT[minIdx] = w;
                        CAND_COLOR[minIdx] = colorForBlock(state, level, SCAN_POS);
                        minWeight = CAND_WEIGHT[0];
                        minIdx = 0;
                        for (int i = 1; i < MAX_CANDIDATES; i++) {
                            if (CAND_WEIGHT[i] < minWeight) {
                                minWeight = CAND_WEIGHT[i];
                                minIdx = i;
                            }
                        }
                    }
                }
            }
        }

        int vis = 0;
        OcclusionPredicate occluder = (x, y, z) -> {
            RAY_POS.set(x, y, z);
            return level.getBlockState(RAY_POS).canOcclude();
        };
        for (int i = 0; i < count; i++) {
            float visibility = traceOcclusion(eyeX, eyeY, eyeZ, CAND_X[i], CAND_Y[i], CAND_Z[i], occluder);
            if (visibility <= 0.0f) continue;
            VIS_DX[vis] = (CAND_X[i] + 0.5f) - eyeX;
            VIS_DY[vis] = (CAND_Y[i] + 0.5f) - eyeY;
            VIS_DZ[vis] = (CAND_Z[i] + 0.5f) - eyeZ;
            VIS_WEIGHT[vis] = CAND_WEIGHT[i] * visibility;
            VIS_COLOR[vis] = CAND_COLOR[i];
            vis++;
        }
        visibleCount = vis;
    }

    static LightGradient projectDirectional(float[] dx, float[] dy, float[] dz, float[] weights, LightTint[] colors,
            int count, float yawDeg, float pitchDeg, boolean directional, LightTint heldColor, float heldWeight) {
        double yawRad = Math.toRadians(yawDeg);
        double pitchRad = Math.toRadians(pitchDeg);
        float sinYaw = (float) Math.sin(yawRad);
        float cosYaw = (float) Math.cos(yawRad);
        float sinPitch = (float) Math.sin(pitchRad);
        float cosPitch = (float) Math.cos(pitchRad);

        // Camera right = (-cosYaw, 0, -sinYaw), camera up = right x forward
        float rightX = -cosYaw;
        float rightZ = -sinYaw;
        float upX = -sinYaw * sinPitch;
        float upY = cosPitch;
        float upZ = cosYaw * sinPitch;

        float sumR = 0.0f, sumG = 0.0f, sumB = 0.0f, totalW = 0.0f;
        float tlR = 0.0f, tlG = 0.0f, tlB = 0.0f, tlW = 0.0f;
        float trR = 0.0f, trG = 0.0f, trB = 0.0f, trW = 0.0f;
        float blR = 0.0f, blG = 0.0f, blB = 0.0f, blW = 0.0f;
        float brR = 0.0f, brG = 0.0f, brB = 0.0f, brW = 0.0f;

        for (int i = 0; i < count; i++) {
            float w = weights[i];
            if (w <= 0.0f) continue;
            LightTint c = colors[i];
            sumR += c.red() * w;
            sumG += c.green() * w;
            sumB += c.blue() * w;
            totalW += w;

            if (!directional) continue;

            float rx = dx[i];
            float ry = dy[i];
            float rz = dz[i];
            float dist = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
            float uRight = 0.5f;
            float vBottom = 0.5f;
            if (dist > 0.001f) {
                float invDist = 1.0f / dist;
                float nx = rx * invDist;
                float ny = ry * invDist;
                float nz = rz * invDist;
                uRight = LightmapSampler.clamp01((nx * rightX + nz * rightZ) * 0.5f + 0.5f);
                vBottom = LightmapSampler.clamp01(-(nx * upX + ny * upY + nz * upZ) * 0.5f + 0.5f);
            }
            float uLeft = 1.0f - uRight;
            float vTop = 1.0f - vBottom;

            float wTL = w * uLeft * vTop;
            float wTR = w * uRight * vTop;
            float wBL = w * uLeft * vBottom;
            float wBR = w * uRight * vBottom;

            tlR += c.red() * wTL; tlG += c.green() * wTL; tlB += c.blue() * wTL; tlW += wTL;
            trR += c.red() * wTR; trG += c.green() * wTR; trB += c.blue() * wTR; trW += wTR;
            blR += c.red() * wBL; blG += c.green() * wBL; blB += c.blue() * wBL; blW += wBL;
            brR += c.red() * wBR; brG += c.green() * wBR; brB += c.blue() * wBR; brW += wBR;
        }

        if (heldColor != null && heldWeight > 0.0f) {
            sumR += heldColor.red() * heldWeight;
            sumG += heldColor.green() * heldWeight;
            sumB += heldColor.blue() * heldWeight;
            totalW += heldWeight;
            if (directional) {
                float q = heldWeight * 0.25f;
                tlR += heldColor.red() * q; tlG += heldColor.green() * q; tlB += heldColor.blue() * q; tlW += q;
                trR += heldColor.red() * q; trG += heldColor.green() * q; trB += heldColor.blue() * q; trW += q;
                blR += heldColor.red() * q; blG += heldColor.green() * q; blB += heldColor.blue() * q; blW += q;
                brR += heldColor.red() * q; brG += heldColor.green() * q; brB += heldColor.blue() * q; brW += q;
            }
        }

        if (totalW <= 0.0f) return null;
        LightTint center = normalizePeak(sumR / totalW, sumG / totalW, sumB / totalW);
        if (!directional) return LightGradient.uniform(center);

        LightTint tl = tlW > 0.0001f ? normalizePeak(tlR / tlW, tlG / tlW, tlB / tlW) : center;
        LightTint tr = trW > 0.0001f ? normalizePeak(trR / trW, trG / trW, trB / trW) : center;
        LightTint bl = blW > 0.0001f ? normalizePeak(blR / blW, blG / blW, blB / blW) : center;
        LightTint br = brW > 0.0001f ? normalizePeak(brR / brW, brG / brW, brB / brW) : center;
        return new LightGradient(tl, tr, bl, br);
    }

    static float traceOcclusion(float x0, float y0, float z0, int tx, int ty, int tz, OcclusionPredicate occluder) {
        int ix = (int) Math.floor(x0);
        int iy = (int) Math.floor(y0);
        int iz = (int) Math.floor(z0);
        if (ix == tx && iy == ty && iz == tz) return 1.0f;

        float dx = (tx + 0.5f) - x0;
        float dy = (ty + 0.5f) - y0;
        float dz = (tz + 0.5f) - z0;

        int stepX = dx > 0.0f ? 1 : (dx < 0.0f ? -1 : 0);
        int stepY = dy > 0.0f ? 1 : (dy < 0.0f ? -1 : 0);
        int stepZ = dz > 0.0f ? 1 : (dz < 0.0f ? -1 : 0);

        float tDeltaX = dx == 0.0f ? Float.POSITIVE_INFINITY : Math.abs(1.0f / dx);
        float tDeltaY = dy == 0.0f ? Float.POSITIVE_INFINITY : Math.abs(1.0f / dy);
        float tDeltaZ = dz == 0.0f ? Float.POSITIVE_INFINITY : Math.abs(1.0f / dz);

        float tMaxX = dx > 0.0f ? ((ix + 1) - x0) / dx : (dx < 0.0f ? (x0 - ix) / (-dx) : Float.POSITIVE_INFINITY);
        float tMaxY = dy > 0.0f ? ((iy + 1) - y0) / dy : (dy < 0.0f ? (y0 - iy) / (-dy) : Float.POSITIVE_INFINITY);
        float tMaxZ = dz > 0.0f ? ((iz + 1) - z0) / dz : (dz < 0.0f ? (z0 - iz) / (-dz) : Float.POSITIVE_INFINITY);

        int maxSteps = Math.abs(tx - ix) + Math.abs(ty - iy) + Math.abs(tz - iz);
        int hits = 0;

        for (int step = 0; step < maxSteps; step++) {
            if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                ix += stepX;
                tMaxX += tDeltaX;
            } else if (tMaxY < tMaxZ) {
                iy += stepY;
                tMaxY += tDeltaY;
            } else {
                iz += stepZ;
                tMaxZ += tDeltaZ;
            }
            if (ix == tx && iy == ty && iz == tz) break;
            if (occluder.isOccluding(ix, iy, iz)) {
                hits++;
                if (hits >= 2) return 0.0f;
            }
        }
        return hits == 0 ? 1.0f : SINGLE_WALL_ATTENUATION;
    }

    private static LightTint colorForBlock(BlockState state, ClientLevel level, BlockPos pos) {
        Block block = state.getBlock();
        LightTint cached = BLOCK_COLORS.get(block);
        if (cached != null) return cached;
        int mapRgb = 0;
        try {
            mapRgb = state.getMapColor(level, pos).col;
        } catch (RuntimeException ignored) {}
        LightTint resolved = colorForId(block.getDescriptionId(), mapRgb);
        BLOCK_COLORS.put(block, resolved);
        return resolved;
    }

    private static LightTint colorForHeldItem(ItemStack stack) {
        if (stack.is(Items.LAVA_BUCKET)) return LAVA_LIGHT;
        if (stack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            LightTint cached = BLOCK_COLORS.get(block);
            if (cached != null) return cached;
            return colorForId(block.getDescriptionId(), 0);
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
