package net.rasanovum.candlelit.mixin;

//? if forge {
/*import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.19 {
import net.minecraftforge.client.gui.ForgeIngameGui;
@Mixin(value = ForgeIngameGui.class, priority = 2000, remap = false)
//?} else {
import net.minecraftforge.client.gui.overlay.ForgeGui;
@Mixin(value = ForgeGui.class, priority = 2000, remap = false)
//?}
abstract class ForgeHudMixin {
    //? if <1.20 {
    @Inject(method = {"renderHelmet", "renderFrostbite", "renderSleepFade", "renderHUDText", "renderFPSGraph"}, at = @At("HEAD"))
    private void candlelit$untintedStart(CallbackInfo ci) { GuiTint.pushUntinted(); }

    @Inject(method = {"renderHelmet", "renderFrostbite", "renderSleepFade", "renderHUDText", "renderFPSGraph"}, at = @At("RETURN"))
    private void candlelit$untintedEnd(CallbackInfo ci) { GuiTint.popUntinted(); }
    //?} else {
    @Inject(method = {"renderFrostbite", "renderFPSGraph"}, at = @At("HEAD"))
    private void candlelit$frostbiteStart(net.minecraft.client.gui.GuiGraphics graphics, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = {"renderFrostbite", "renderFPSGraph"}, at = @At("RETURN"))
    private void candlelit$frostbiteEnd(net.minecraft.client.gui.GuiGraphics graphics, CallbackInfo ci) { GuiTint.popUntinted(graphics); }

    @Inject(method = "renderHelmet", at = @At("HEAD"))
    private void candlelit$helmetStart(float tick, net.minecraft.client.gui.GuiGraphics graphics, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = "renderHelmet", at = @At("RETURN"))
    private void candlelit$helmetEnd(float tick, net.minecraft.client.gui.GuiGraphics graphics, CallbackInfo ci) { GuiTint.popUntinted(graphics); }

    @Inject(method = {"renderSleepFade", "renderHUDText"}, at = @At("HEAD"))
    private void candlelit$sleepStart(int width, int height, net.minecraft.client.gui.GuiGraphics graphics, CallbackInfo ci) { GuiTint.pushUntinted(graphics); }
    @Inject(method = {"renderSleepFade", "renderHUDText"}, at = @At("RETURN"))
    private void candlelit$sleepEnd(int width, int height, net.minecraft.client.gui.GuiGraphics graphics, CallbackInfo ci) { GuiTint.popUntinted(graphics); }
    //?}
}
*///?}
