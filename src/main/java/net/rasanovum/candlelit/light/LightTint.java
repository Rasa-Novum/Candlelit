package net.rasanovum.candlelit.light;

public record LightTint(float red, float green, float blue) {
    public static final LightTint WHITE = new LightTint(1, 1, 1);
    public LightTint lerp(LightTint other, float amount) {
        return new LightTint(red + (other.red - red) * amount, green + (other.green - green) * amount, blue + (other.blue - blue) * amount);
    }
    public int tintArgb(int argb) {
        return (argb & 0xff000000) | channel((argb >>> 16) & 255, red) << 16
                | channel((argb >>> 8) & 255, green) << 8 | channel(argb & 255, blue);
    }
    public static int channel(int value, float factor) {
        return Math.max(0, Math.min(255, Math.round(value * factor)));
    }
}
