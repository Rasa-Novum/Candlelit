package net.rasanovum.candlelit.mixin;

//? if <1.19 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(BufferUploader.class)
abstract class ImmediateShaderColorMixin {
    @Redirect(method = "_end", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getShaderColor()[F"))
    private static float[] candlelit$color() { return GuiTint.shaderColor(RenderSystem.getShaderColor()); }
}
*///?}
