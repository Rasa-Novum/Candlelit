package net.rasanovum.candlelit.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.20 {
 /*import com.mojang.blaze3d.vertex.PoseStack;
 *///?} elif <26.1 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}

@Mixin(value = Screen.class, priority = 2000)
abstract class ScreenMixin {
    //? if >=26.1 {
    /*@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
    private void candlelit$begin(GuiGraphicsExtractor graphics, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.begin((Screen)(Object)this, tick);
    }
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"))
    private void candlelit$end(GuiGraphicsExtractor graphics, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.end();
        graphics.nextStratum();
    }
    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void candlelit$backgroundStart(GuiGraphicsExtractor graphics, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.pushUntinted(graphics);
    }
    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void candlelit$backgroundEnd(GuiGraphicsExtractor graphics, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.popUntinted(graphics);
    }
    @Inject(method = "extractTransparentBackground", at = @At("HEAD"))
    private void candlelit$transparentStart(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        GuiTint.pushUntinted(graphics);
    }
    @Inject(method = "extractTransparentBackground", at = @At("RETURN"))
    private void candlelit$transparentEnd(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        GuiTint.popUntinted(graphics);
    }
    *///?} else {
    //? if >=1.20 {
    @Inject(method = "renderWithTooltip", at = @At("HEAD"))
    private void candlelit$begin(GuiGraphics graphics, int x, int y, float tick, CallbackInfo ci) {
        graphics.flush();
        GuiTint.begin((Screen)(Object)this, tick);
    }
    @Inject(method = "renderWithTooltip", at = @At("RETURN"))
    private void candlelit$end(GuiGraphics graphics, int x, int y, float tick, CallbackInfo ci) {
        graphics.flush();
        GuiTint.end();
    }
    //?}
    //? if >=1.21.1 {
    @Inject(method = "renderBackground", at = @At("HEAD"))
    private void candlelit$backgroundStart(GuiGraphics graphics, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.pushUntinted(graphics);
    }
    @Inject(method = "renderBackground", at = @At("RETURN"))
    private void candlelit$backgroundEnd(GuiGraphics graphics, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.popUntinted(graphics);
    }
    @Inject(method = "renderBlurredBackground", at = @At("HEAD"))
    private void candlelit$blurStart(float tick, CallbackInfo ci) {
        GuiTint.pushUntinted();
    }
    @Inject(method = "renderBlurredBackground", at = @At("RETURN"))
    private void candlelit$blurEnd(float tick, CallbackInfo ci) {
        GuiTint.popUntinted();
    }
    @Inject(method = "renderTransparentBackground", at = @At("HEAD"))
    private void candlelit$transparentStart(GuiGraphics graphics, CallbackInfo ci) {
        GuiTint.pushUntinted(graphics);
    }
    @Inject(method = "renderTransparentBackground", at = @At("RETURN"))
    private void candlelit$transparentEnd(GuiGraphics graphics, CallbackInfo ci) {
        GuiTint.popUntinted(graphics);
    }
    //?} elif >=1.20 {
    /*@Inject(method = "renderBackground", at = @At("HEAD"))
    private void candlelit$backgroundStart(GuiGraphics graphics, CallbackInfo ci) {
        GuiTint.pushUntinted(graphics);
    }
    @Inject(method = "renderBackground", at = @At("RETURN"))
    private void candlelit$backgroundEnd(GuiGraphics graphics, CallbackInfo ci) {
        GuiTint.popUntinted(graphics);
    }
    *///?} else {
    /*@Inject(method = "renderBackground(Lcom/mojang/blaze3d/vertex/PoseStack;I)V", at = @At("HEAD"))
    private void candlelit$backgroundStart(PoseStack pose, int offset, CallbackInfo ci) {
        GuiTint.pushUntinted();
    }
    @Inject(method = "renderBackground(Lcom/mojang/blaze3d/vertex/PoseStack;I)V", at = @At("RETURN"))
    private void candlelit$backgroundEnd(PoseStack pose, int offset, CallbackInfo ci) {
        GuiTint.popUntinted();
    }
    *///?}
    //?}
}

