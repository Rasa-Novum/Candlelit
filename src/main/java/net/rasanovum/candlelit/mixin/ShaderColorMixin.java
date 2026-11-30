package net.rasanovum.candlelit.mixin;

//? if <26.1 {
import com.mojang.blaze3d.systems.RenderSystem;
import net.rasanovum.candlelit.render.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//? if >=1.21.1 {
import net.minecraft.client.renderer.ShaderInstance;
@Mixin(ShaderInstance.class)
//?} else {
/*import com.mojang.blaze3d.vertex.VertexBuffer;
@Mixin(VertexBuffer.class)
*///?}
abstract class ShaderColorMixin {
    //? if >=1.21.1 {
    @Redirect(method = "setDefaultUniforms", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getShaderColor()[F"))
    //?} else {
    /*@Redirect(method = "_drawWithShader", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getShaderColor()[F"))
    *///?}
    private float[] candlelit$color() { return GuiTint.shaderColor(RenderSystem.getShaderColor()); }
}
//?}
