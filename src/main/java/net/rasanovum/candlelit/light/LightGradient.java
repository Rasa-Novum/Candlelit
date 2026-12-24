package net.rasanovum.candlelit.light;

public record LightGradient(LightTint topLeft, LightTint topRight, LightTint bottomLeft, LightTint bottomRight) {
    public static final LightGradient WHITE = uniform(LightTint.WHITE);

    public static LightGradient uniform(LightTint tint) {
        return new LightGradient(tint, tint, tint, tint);
    }

    public boolean isUniform() {
        return topLeft.equals(topRight) && topLeft.equals(bottomLeft) && topLeft.equals(bottomRight);
    }

    public LightTint average() {
        return isUniform() ? topLeft : sample(0.5f, 0.5f);
    }

    public LightTint sample(float u, float v) {
        if (isUniform()) return topLeft;
        float cu = LightmapSampler.clamp01(u);
        float cv = LightmapSampler.clamp01(v);
        LightTint top = topLeft.lerp(topRight, cu);
        LightTint bottom = bottomLeft.lerp(bottomRight, cu);
        return top.lerp(bottom, cv);
    }
}
