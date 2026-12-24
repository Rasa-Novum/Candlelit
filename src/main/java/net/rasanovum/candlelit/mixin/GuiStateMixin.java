package net.rasanovum.candlelit.mixin;

//? if >=26.1 {
/*import java.util.function.Consumer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.rasanovum.candlelit.render.TintedNode;
import net.rasanovum.candlelit.render.VertexTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderState.class)
abstract class GuiStateMixin {
    @Inject(method = "lambda$forEachElement$0", at = @At("HEAD"))
    private static void candlelit$begin(Consumer<?> consumer, @Coerce Object node, CallbackInfo ci) {
        VertexTint.begin(((TintedNode)node).candlelit$gradient());
    }
    @Inject(method = "lambda$forEachElement$0", at = @At("RETURN"))
    private static void candlelit$end(Consumer<?> consumer, @Coerce Object node, CallbackInfo ci) {
        VertexTint.end();
    }
}
*///?}
