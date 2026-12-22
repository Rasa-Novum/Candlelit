package net.rasanovum.candlelit.mixin;

import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.20 {
/*import net.minecraft.client.gui.Gui;
@Mixin(value = Gui.class, priority = 2000)
*///?} elif <26.1 {
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
//? if >=1.21.1 {
import net.minecraft.client.DeltaTracker;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
*///?}
//? if <1.21.1 && fabric {
/*import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.injection.Redirect;
*///?}
@Mixin(value = Gui.class, priority = 2000)
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
//? if <26.2 {
import net.minecraft.client.gui.Gui;
@Mixin(value = Gui.class, priority = 2000)
//?} else {
import net.minecraft.client.gui.Hud;
@Mixin(value = Hud.class, priority = 2000)
//?}
*///?}
abstract class HudMixin {
    //? if <1.20 {
    /*@Inject(method = {"renderVignette", "renderTextureOverlay", "renderSpyglassOverlay", "renderPortalOverlay", "renderCrosshair"}, at = @At("HEAD"))
    private void candlelit$untintedStart(CallbackInfo ci) { GuiTint.pushUntinted(); }

    @Inject(method = {"renderVignette", "renderTextureOverlay", "renderSpyglassOverlay", "renderPortalOverlay", "renderCrosshair"}, at = @At("RETURN"))
    private void candlelit$untintedEnd(CallbackInfo ci) { GuiTint.popUntinted(); }
    *///?} else {
    //? if >=26.1 {
    /*@Inject(method = {"extractCameraOverlays", "extractCrosshair", "extractSleepOverlay"}, at = @At("HEAD"))
    private void candlelit$untintedStart(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }

    @Inject(method = {"extractCameraOverlays", "extractCrosshair", "extractSleepOverlay"}, at = @At("RETURN"))
    private void candlelit$untintedEnd(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) { GuiTint.popUntinted(graphics); }
    *///?} else {
    //? if >=1.21.1 {
    @Inject(method = {"renderCameraOverlays", "renderCrosshair", "renderSleepOverlay"}, at = @At("HEAD"))
    private void candlelit$untintedStart(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = {"renderCameraOverlays", "renderCrosshair", "renderSleepOverlay"}, at = @At("RETURN"))
    private void candlelit$untintedEnd(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) { GuiTint.popUntinted(graphics); }
    //?} else {
    /*@Inject(method = "renderCrosshair", at = @At("HEAD"))
    private void candlelit$crosshairStart(GuiGraphics graphics, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void candlelit$crosshairEnd(GuiGraphics graphics, CallbackInfo ci) { GuiTint.popUntinted(graphics); }

    @Inject(method = {"renderSpyglassOverlay", "renderPortalOverlay"}, at = @At("HEAD"))
    private void candlelit$overlayStart(GuiGraphics graphics, float value, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = {"renderSpyglassOverlay", "renderPortalOverlay"}, at = @At("RETURN"))
    private void candlelit$overlayEnd(GuiGraphics graphics, float value, CallbackInfo ci) { GuiTint.popUntinted(graphics); }

    @Inject(method = "renderTextureOverlay", at = @At("HEAD"))
    private void candlelit$textureStart(GuiGraphics graphics, ResourceLocation texture, float alpha, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = "renderTextureOverlay", at = @At("RETURN"))
    private void candlelit$textureEnd(GuiGraphics graphics, ResourceLocation texture, float alpha, CallbackInfo ci) { GuiTint.popUntinted(graphics); }

    @Inject(method = "renderVignette", at = @At("HEAD"))
    private void candlelit$vignetteStart(GuiGraphics graphics, Entity entity, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = "renderVignette", at = @At("RETURN"))
    private void candlelit$vignetteEnd(GuiGraphics graphics, Entity entity, CallbackInfo ci) { GuiTint.popUntinted(graphics); }
    *///?}
    //? if <1.21.1 && fabric {
    /*
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V"))
    private void candlelit$sleepFade(GuiGraphics graphics, RenderType type, int x1, int y1, int x2, int y2, int color) {
        GuiTint.pushUntinted(graphics);
        try { graphics.fill(type, x1, y1, x2, y2, color); }
        finally { GuiTint.popUntinted(graphics); }
    }
    *///?}
    //?}
    //?}
}
