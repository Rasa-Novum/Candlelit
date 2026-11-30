package net.rasanovum.candlelit.mixin;

//? if >=26.1 {
/*import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.rasanovum.candlelit.render.VertexTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {
    @Redirect(method = "addElementToMesh", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/GuiElementRenderState;buildVertices(Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"))
    private void candlelit$build(GuiElementRenderState element, VertexConsumer consumer) {
        element.buildVertices(VertexTint.wrap(consumer));
    }
}
*///?}
