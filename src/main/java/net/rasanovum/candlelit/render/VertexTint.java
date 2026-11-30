package net.rasanovum.candlelit.render;

//? if >=26.1 {
/*import com.mojang.blaze3d.vertex.VertexConsumer;
import net.rasanovum.candlelit.light.LightTint;

public final class VertexTint implements VertexConsumer {
    private static final ThreadLocal<LightTint> CURRENT = ThreadLocal.withInitial(() -> LightTint.WHITE);
    private final VertexConsumer delegate;
    private final LightTint tint;
    private VertexTint(VertexConsumer delegate, LightTint tint) { this.delegate = delegate; this.tint = tint; }
    public static void begin(LightTint tint) { CURRENT.set(tint); }
    public static void end() { CURRENT.remove(); }
    public static VertexConsumer wrap(VertexConsumer vertex) {
        LightTint tint = CURRENT.get();
        return tint.equals(LightTint.WHITE) ? vertex : new VertexTint(vertex, tint);
    }
    @Override public VertexConsumer addVertex(float x, float y, float z) { delegate.addVertex(x,y,z); return this; }
    @Override public VertexConsumer setColor(int r, int g, int b, int a) {
        delegate.setColor(LightTint.channel(r,tint.red()), LightTint.channel(g,tint.green()), LightTint.channel(b,tint.blue()), a); return this;
    }
    @Override public VertexConsumer setColor(int argb) { delegate.setColor(tint.tintArgb(argb)); return this; }
    @Override public VertexConsumer setUv(float u,float v) { delegate.setUv(u,v); return this; }
    @Override public VertexConsumer setUv1(int u,int v) { delegate.setUv1(u,v); return this; }
    @Override public VertexConsumer setUv2(int u,int v) { delegate.setUv2(u,v); return this; }
    @Override public VertexConsumer setNormal(float x,float y,float z) { delegate.setNormal(x,y,z); return this; }
    @Override public VertexConsumer setLineWidth(float width) { delegate.setLineWidth(width); return this; }
*///?}
//? if >=26.3 {
/*    @Override public VertexConsumer setUv3(float u,float v) { delegate.setUv3(u,v); return this; }
*///?}
//? if >=26.1 {
/*}
*///?}
