package net.rasanovum.candlelit.light;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ShaderCompat {
    private static final BooleanSupplier IRIS = iris();
    private static final BooleanSupplier OPTIFINE = optifine();
    private ShaderCompat() {}
    public static boolean active() { return IRIS.getAsBoolean() || OPTIFINE.getAsBoolean(); }
    private interface Probe { boolean test() throws ReflectiveOperationException; }
    private static BooleanSupplier safe(Probe probe) {
        return () -> {
            try { return probe.test(); }
            catch (ReflectiveOperationException | LinkageError | RuntimeException e) { return false; }
        };
    }
    private static BooleanSupplier iris() {
        for (String name : new String[]{"net.irisshaders.iris.api.v0.IrisApi", "net.coderbot.iris.api.v0.IrisApi"}) {
            try {
                Class<?> api = Class.forName(name);
                Method instance = api.getMethod("getInstance");
                Method inUse = api.getMethod("isShaderPackInUse");
                return safe(() -> Boolean.TRUE.equals(inUse.invoke(instance.invoke(null))));
            } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {}
        }
        return () -> false;
    }
    private static BooleanSupplier optifine() {
        try {
            Class<?> type = Class.forName("net.optifine.shaders.Shaders");
            try {
                Field loaded = type.getField("shaderPackLoaded");
                return safe(() -> loaded.getBoolean(null));
            } catch (NoSuchFieldException ignored) {
                Method method = type.getMethod("isShaderPackInitialized");
                return safe(() -> Boolean.TRUE.equals(method.invoke(null)));
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) { return () -> false; }
    }
    static int heldItemLight(Player player) {
        return Math.max(itemLight(player.getMainHandItem()), itemLight(player.getOffhandItem()));
    }
    static int itemLight(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return emission(stack.is(Items.LAVA_BUCKET), stack.getItem() instanceof BlockItem block
                ? block.getBlock().defaultBlockState().getLightEmission() : 0);
    }
    static int emission(boolean lavaBucket, int blockEmission) {
        return lavaBucket ? 15 : Math.max(0, Math.min(15, blockEmission));
    }
}
