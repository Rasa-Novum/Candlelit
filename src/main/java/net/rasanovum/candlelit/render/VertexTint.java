package net.rasanovum.candlelit.render;

//? if >=26.1 {
/*import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.rasanovum.candlelit.light.LightGradient;
import net.rasanovum.candlelit.light.LightTint;

public final class VertexTint implements VertexConsumer {
    private static final ThreadLocal<LightGradient> CURRENT = ThreadLocal.withInitial(() -> LightGradient.WHITE);
    private static final ThreadLocal<Float> GUI_WIDTH = ThreadLocal.withInitial(() -> 0.0f);
    private static final ThreadLocal<Float> GUI_HEIGHT = ThreadLocal.withInitial(() -> 0.0f);
    private final VertexConsumer delegate;
    private final LightGradient gradient;
    private final float guiWidth;
    private final float guiHeight;
    private float currentU = 0.5f;
    private float currentV = 0.5f;

    private VertexTint(VertexConsumer delegate, LightGradient gradient, float guiWidth, float guiHeight) {
        this.delegate = delegate;
        this.gradient = gradient;
        this.guiWidth = guiWidth;
        this.guiHeight = guiHeight;
    }

    public static void begin(LightGradient gradient) {
        LightGradient safe = gradient == null ? LightGradient.WHITE : gradient;
        CURRENT.set(safe);
        if (!safe.isUniform()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getWindow() != null) {
                GUI_WIDTH.set((float) mc.getWindow().getGuiScaledWidth());
                GUI_HEIGHT.set((float) mc.getWindow().getGuiScaledHeight());
            } else {
                GUI_WIDTH.set(0.0f);
                GUI_HEIGHT.set(0.0f);
            }
        }
    }

    public static void end() {
        CURRENT.remove();
        GUI_WIDTH.remove();
        GUI_HEIGHT.remove();
    }

    public static VertexConsumer wrap(VertexConsumer vertex) {
        LightGradient gradient = CURRENT.get();
        return gradient.equals(LightGradient.WHITE)
                ? vertex
                : new VertexTint(vertex, gradient, GUI_WIDTH.get(), GUI_HEIGHT.get());
    }

    static float screenFraction(float coord, float size) {
        if (size <= 0.0f) return 0.5f;
        float normalized = coord / size;
        float mapped = (normalized - 0.25f) / 0.5f;
        return Math.max(0.0f, Math.min(1.0f, mapped));
    }

    private LightTint activeTint() {
        return gradient.isUniform() ? gradient.topLeft() : gradient.sample(currentU, currentV);
    }

    @Override public VertexConsumer addVertex(float x, float y, float z) {
        if (!gradient.isUniform()) {
            if (guiWidth > 0.0f) currentU = screenFraction(x, guiWidth);
            if (guiHeight > 0.0f) currentV = screenFraction(y, guiHeight);
        }
        delegate.addVertex(x, y, z);
        return this;
    }
    @Override public VertexConsumer setColor(int r, int g, int b, int a) {
        LightTint tint = activeTint();
        delegate.setColor(LightTint.channel(r, tint.red()), LightTint.channel(g, tint.green()), LightTint.channel(b, tint.blue()), a);
        return this;
    }
    @Override public VertexConsumer setColor(int argb) { delegate.setColor(activeTint().tintArgb(argb)); return this; }
    @Override public VertexConsumer setUv(float u, float v) { delegate.setUv(u, v); return this; }
    @Override public VertexConsumer setUv1(int u, int v) { delegate.setUv1(u, v); return this; }
    @Override public VertexConsumer setUv2(int u, int v) { delegate.setUv2(u, v); return this; }
    @Override public VertexConsumer setNormal(float x, float y, float z) { delegate.setNormal(x, y, z); return this; }
    @Override public VertexConsumer setLineWidth(float width) { delegate.setLineWidth(width); return this; }
*///?}
//? if >=26.3 {
/*    @Override public VertexConsumer setUv3(float u, float v) { delegate.setUv3(u, v); return this; }
*///?}
//? if >=26.1 {
/*}
*///?}
