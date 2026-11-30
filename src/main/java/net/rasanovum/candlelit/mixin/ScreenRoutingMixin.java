package net.rasanovum.candlelit.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <26.2 {
import net.minecraft.client.Minecraft;
@Mixin(Minecraft.class)
//?} else {
/*import net.minecraft.client.gui.Gui;
@Mixin(Gui.class)
*///?}
abstract class ScreenRoutingMixin {
    //? if <26.2 {
    @Shadow public Screen screen;
    //?} else {
    /*@Shadow private Screen screen;
    *///?}

    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("RETURN"))
    private void candlelit$screenChanged(Screen requested, CallbackInfo ci) {
        GuiTint.screenChanged(this.screen);
    }
}
