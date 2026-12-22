package net.rasanovum.candlelit;

import net.rasanovum.candlelit.config.CandlelitConfig;
import net.rasanovum.candlelit.render.GuiTint;

//? if fabric {
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.rasanovum.candlelit.api.CandlelitApi;
public final class Candlelit implements ClientModInitializer {
    @Override public void onInitializeClient() {
        CandlelitConfig.initialize();
        GuiTint.registerHudWrapper();
        for (var mod : FabricLoader.getInstance().getAllMods()) {
            CustomValue value = mod.getMetadata().getCustomValue("candlelit.excluded_screens");
            if (value == null) {
                CustomValue namespace = mod.getMetadata().getCustomValue("candlelit");
                if (namespace != null && namespace.getType() == CustomValue.CvType.OBJECT)
                    value = namespace.getAsObject().get("excluded_screens");
            }
            if (value == null || value.getType() != CustomValue.CvType.ARRAY) continue;
            for (CustomValue entry : value.getAsArray()) {
                if (entry.getType() == CustomValue.CvType.STRING) CandlelitApi.excludeScreenClassName(entry.getAsString());
            }
        }
    }
}
//?} elif forge {
/*import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.api.distmarker.Dist;
import net.rasanovum.candlelit.api.CandlelitApi;
@Mod("candlelit")
public final class Candlelit {
    public Candlelit() {
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        CandlelitConfig.initialize();
        GuiTint.registerHudWrapper();
        for (var mod : ModList.get().getMods()) {
            CandlelitApi.registerMetadata(mod.getModProperties().get("candlelit.excluded_screens"));
        }
    }
}
*///?} else {
/*import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModList;
import net.neoforged.api.distmarker.Dist;
import net.rasanovum.candlelit.api.CandlelitApi;
@Mod(value = "candlelit", dist = Dist.CLIENT)
public final class Candlelit {
    public Candlelit() {
        CandlelitConfig.initialize();
        GuiTint.registerHudWrapper();
        for (var mod : ModList.get().getMods()) {
            CandlelitApi.registerMetadata(mod.getModProperties().get("candlelit.excluded_screens"));
        }
    }
}
*///?}
