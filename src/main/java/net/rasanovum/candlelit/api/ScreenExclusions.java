package net.rasanovum.candlelit.api;

import java.util.List;
import net.minecraft.client.gui.screens.*;
//? if >=1.21.1 {
import net.minecraft.client.gui.screens.options.OptionsScreen;
//?}

final class ScreenExclusions {
    private static final List<Class<? extends Screen>> VANILLA = List.of(
            PauseScreen.class, OptionsScreen.class,
            ChatScreen.class, DeathScreen.class, ConfirmScreen.class, ProgressScreen.class,
            //? if <1.21.1 {
            /*GenericDirtMessageScreen.class
            *///?} else {
            GenericMessageScreen.class
            //?}
            //? if <26.1 {
            , ReceivingLevelScreen.class
            //?} else {
            /*, LevelLoadingScreen.class
            *///?}
    );
    private static final List<String> PACKAGE_PREFIXES = List.of(
            "me.shedaniel.clothconfig", "eu.midnightdust.",
            "dev.isxander.yacl", "net.irisshaders.iris.gui.", "net.coderbot.iris.gui."
    );

    private ScreenExclusions() {}

    static boolean matchesVanilla(Class<?> type) {
        for (Class<?> excluded : VANILLA) if (excluded.isAssignableFrom(type)) return true;
        return false;
    }

    static boolean matchesName(String name) {
        for (String prefix : PACKAGE_PREFIXES) if (name.startsWith(prefix)) return true;
        return false;
    }
}
