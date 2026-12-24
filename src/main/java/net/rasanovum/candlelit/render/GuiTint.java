package net.rasanovum.candlelit.render;

import net.minecraft.client.Minecraft;
import net.rasanovum.candlelit.config.CandlelitConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.rasanovum.candlelit.api.CandlelitApi;
import net.rasanovum.candlelit.light.LightGradient;
import net.rasanovum.candlelit.light.LightTint;
import net.rasanovum.candlelit.light.PlayerLightSampler;
import net.rasanovum.rosetta.event.ClientRenderHooks;

//? if >=1.20 && <26.1 {
import net.minecraft.client.gui.GuiGraphics;
//?} elif >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}

public final class GuiTint {
    private static final ThreadLocal<LightGradient> TINT = ThreadLocal.withInitial(() -> LightGradient.WHITE);
    private static final ThreadLocal<Integer> UNTINTED = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Integer> SCOPE_UNTINTED = new ThreadLocal<>();
    private static final ScreenRouting ROUTING = new ScreenRouting();
    private GuiTint() {}

    public static void registerHudWrapper() {
        //? if <1.20 {
        /*ClientRenderHooks.wrapHud((graphics, tick, render) -> GuiTint.renderOverlay(tick, render));
        *///?} else {
        ClientRenderHooks.wrapHud(GuiTint::renderOverlay);
        //?}
    }

    public static void screenChanged(Screen next) {
        ROUTING.update(next != null, next instanceof AbstractContainerScreen<?>, CandlelitApi.isExcluded(next));
    }
    public static void begin(Screen screen, float partialTick) {
        begin(!ROUTING.isExcluded() && !CandlelitApi.isExcluded(screen), partialTick);
    }
    public static void beginOverlay(float partialTick) {
        if (!CandlelitConfig.enableOverlay) { begin(LightGradient.WHITE); return; }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || mc.player == null) { begin(LightGradient.WHITE); return; }
        //? if <26.2 {
        boolean visible = !mc.options.hideGui;
        //?} else {
        /*boolean visible = !mc.gui.hud.isHidden();
        *///?}
        begin(visible, partialTick);
    }
    private static void begin(boolean allowed, float partialTick) {
        begin(allowed ? PlayerLightSampler.sampleGradient(Minecraft.getInstance(), partialTick) : LightGradient.WHITE);
    }
    static void begin(LightTint tint) {
        begin(LightGradient.uniform(tint));
    }
    static void begin(LightGradient gradient) {
        if (SCOPE_UNTINTED.get() == null) SCOPE_UNTINTED.set(UNTINTED.get());
        TINT.set(gradient);
    }
    public static void end() {
        TINT.remove();
        Integer saved = SCOPE_UNTINTED.get();
        if (saved != null) {
            SCOPE_UNTINTED.remove();
            if (UNTINTED.get() > saved) setUntinted(saved);
        }
    }
    public static LightTint current() { return currentGradient().average(); }
    public static LightGradient currentGradient() { return UNTINTED.get() == 0 ? TINT.get() : LightGradient.WHITE; }
    public static void pushUntinted() { UNTINTED.set(UNTINTED.get() + 1); }
    public static void popUntinted() { setUntinted(UNTINTED.get() - 1); }
    private static void setUntinted(int depth) {
        if (depth <= 0) UNTINTED.remove();
        else UNTINTED.set(depth);
    }
    //? if <1.20 {
    /*public static void renderOverlay(float tick, Runnable render) {
        beginOverlay(tick);
        try { render.run(); }
        finally { end(); }
    }
    *///?} else {
    //? if <26.1 {
    public static void renderOverlay(GuiGraphics graphics, float tick, Runnable render) {
    //?} else {
    /*public static void renderOverlay(GuiGraphicsExtractor graphics, float tick, Runnable render) {
    *///?}
        transition(graphics, () -> beginOverlay(tick));
        try { render.run(); }
        finally { transition(graphics, GuiTint::end); }
    }
    //? if <26.1 {
    public static void pushUntinted(GuiGraphics graphics) { transition(graphics, GuiTint::pushUntinted); }
    public static void popUntinted(GuiGraphics graphics) { transition(graphics, GuiTint::popUntinted); }
    private static void transition(GuiGraphics graphics, Runnable change) {
        graphics.flush();
        change.run();
    }
    //?} else {
    /*public static void pushUntinted(GuiGraphicsExtractor graphics) { transition(graphics, GuiTint::pushUntinted); }
    public static void popUntinted(GuiGraphicsExtractor graphics) { transition(graphics, GuiTint::popUntinted); }
    private static void transition(GuiGraphicsExtractor graphics, Runnable change) {
        change.run();
        graphics.nextStratum();
    }
    *///?}
    //?}
    public static float[] shaderColor(float[] color) {
        LightTint tint = current();
        return tint.equals(LightTint.WHITE) ? color : new float[]{color[0]*tint.red(), color[1]*tint.green(), color[2]*tint.blue(), color[3]};
    }
}
