package net.rasanovum.candlelit.light;

import net.rasanovum.candlelit.config.CandlelitConfig;

public final class TintSmoother {
    private Object world;
    private LightTint current = LightTint.WHITE;
    private long last;
    private boolean initialized;
    public LightTint update(Object world, LightTint target, long now) {
        if (CandlelitConfig.transitionSeconds <= 0 || !initialized || this.world != world || now < last) {
            current = target;
            initialized = true;
        } else {
            current = current.lerp(target, (float) -Math.expm1(-(now - last) / (CandlelitConfig.transitionSeconds * 1_000_000_000.0)));
        }
        this.world = world;
        last = now;
        return current;
    }
}
