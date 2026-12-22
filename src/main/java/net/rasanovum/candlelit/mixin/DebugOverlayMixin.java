package net.rasanovum.candlelit.mixin;

import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.20 && <26.1 {
import net.minecraft.client.gui.GuiGraphics;
//?} elif >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}

@Mixin(value = DebugScreenOverlay.class, priority = 2000)
abstract class DebugOverlayMixin {
    //? if <26.1 {
    @Inject(method = "render", at = @At("HEAD"))
    //?} else {
    /*@Inject(method = "extractRenderState", at = @At("HEAD"))
    *///?}
    //? if <1.20 {
    /*private void candlelit$untintedStart(CallbackInfo ci) { GuiTint.pushUntinted(); }
    *///?} elif <26.1 {
    private void candlelit$untintedStart(GuiGraphics graphics, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    //?} else {
    /*private void candlelit$untintedStart(GuiGraphicsExtractor graphics, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    *///?}

    //? if <26.1 {
    @Inject(method = "render", at = @At("RETURN"))
    //?} else {
    /*@Inject(method = "extractRenderState", at = @At("RETURN"))
    *///?}
    //? if <1.20 {
    /*private void candlelit$untintedEnd(CallbackInfo ci) { GuiTint.popUntinted(); }
    *///?} elif <26.1 {
    private void candlelit$untintedEnd(GuiGraphics graphics, CallbackInfo ci) { GuiTint.popUntinted(graphics); }
    //?} else {
    /*private void candlelit$untintedEnd(GuiGraphicsExtractor graphics, CallbackInfo ci) { GuiTint.popUntinted(graphics); }
    *///?}
}
