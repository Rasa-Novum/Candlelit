package net.rasanovum.candlelit.mixin;

//? if <1.20 {
 /*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.ForgeHooksClient;
import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value = ForgeHooksClient.class, remap = false)
abstract class LegacyScreenRenderMixin {
    @Inject(method = "drawScreenInternal", at = @At("HEAD"))
    private static void candlelit$begin(Screen screen, PoseStack pose, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.begin(screen, tick);
    }
    @Inject(method = "drawScreenInternal", at = @At("RETURN"))
    private static void candlelit$end(Screen screen, PoseStack pose, int x, int y, float tick, CallbackInfo ci) {
        GuiTint.end();
    }
}
*///?}
