package net.rasanovum.candlelit.mixin;

//? if >=26.1 {
/*import net.rasanovum.candlelit.render.GuiTint;
import net.rasanovum.candlelit.render.TintedNode;
import net.rasanovum.candlelit.light.LightTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.state.gui.GuiRenderState$Node")
abstract class GuiNodeMixin implements TintedNode {
    @Unique private LightTint candlelit$tint = LightTint.WHITE;
    @Inject(method = "<init>", at = @At("RETURN"))
    private void candlelit$init(@Coerce Object parent, CallbackInfo ci) {
        candlelit$tint = parent == null ? GuiTint.current() : ((TintedNode)parent).candlelit$tint();
    }
    @Override public LightTint candlelit$tint() { return candlelit$tint; }
}
*///?}
