package net.rasanovum.candlelit.mixin;

import net.minecraft.client.gui.Gui;
import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//? if >=1.21.1 {
import net.minecraft.client.DeltaTracker;
//?}
//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?} elif <26.1 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}
//? if <26.2 {
import net.minecraft.client.renderer.GameRenderer;
@Mixin(GameRenderer.class)
//?} else {
/*import net.minecraft.client.gui.Hud;
@Mixin(Gui.class)
*///?}
abstract class GameRendererHudMixin {
    //? if <1.20 {
    /*@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;render(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"))
    private void candlelit$hud(Gui gui, PoseStack graphics, float tick) {
        GuiTint.renderOverlay(tick, () -> gui.render(graphics, tick));
    }
    *///?} elif <1.21.1 {
    /*@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;F)V"))
    private void candlelit$hud(Gui gui, GuiGraphics graphics, float tick) {
        GuiTint.renderOverlay(graphics, tick, () -> gui.render(graphics, tick));
    }
    *///?} elif <26.1 {
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private void candlelit$hud(Gui gui, GuiGraphics graphics, DeltaTracker delta) {
        GuiTint.renderOverlay(graphics, delta.getGameTimeDeltaPartialTick(false), () -> gui.render(graphics, delta));
    }
    //?} elif <26.2 {
    /*@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"))
    private void candlelit$hud(Gui gui, GuiGraphicsExtractor graphics, DeltaTracker delta) {
        GuiTint.renderOverlay(graphics, delta.getGameTimeDeltaPartialTick(false), () -> gui.extractRenderState(graphics, delta));
    }
    *///?} else {
    /*@Redirect(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"))
    private void candlelit$hud(Hud hud, GuiGraphicsExtractor graphics, DeltaTracker delta) {
        GuiTint.renderOverlay(graphics, delta.getGameTimeDeltaPartialTick(false), () -> hud.extractRenderState(graphics, delta));
    }
    *///?}
}
