package net.rasanovum.candlelit.mixin;

//? if >=26.1 {
/*import net.rasanovum.candlelit.render.GuiTint;
import net.rasanovum.candlelit.render.TintedNode;
import net.rasanovum.candlelit.light.LightGradient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.state.gui.GuiRenderState$Node")
abstract class GuiNodeMixin implements TintedNode {
    @Unique private LightGradient candlelit$gradient = LightGradient.WHITE;
    @Inject(method = "<init>", at = @At("RETURN"))
    private void candlelit$init(@Coerce Object parent, CallbackInfo ci) {
        candlelit$gradient = parent == null ? GuiTint.currentGradient() : ((TintedNode)parent).candlelit$gradient();
    }
    @Override public LightGradient candlelit$gradient() { return candlelit$gradient; }
}
*///?}
