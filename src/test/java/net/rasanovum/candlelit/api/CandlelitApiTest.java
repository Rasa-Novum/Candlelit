package net.rasanovum.candlelit.api;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import net.minecraft.client.gui.screens.*;
//? if >=1.21.1 {
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
//?} else {
/*import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.SkinCustomizationScreen;
*///?}
import net.rasanovum.candlelit.config.CandlelitConfig;

class CandlelitApiTest {
    static class Custom {}
    static class Child extends Custom {}
    static class Named {}
    static class UserExcluded {}
    static class NamedChild extends Named {}
    @Test void matchesVanillaDefaultsWithoutInitializingScreens() {
        assertTrue(CandlelitApi.isExcluded(null));
        for (Class<?> root : List.of(PauseScreen.class, OptionsScreen.class,
                ChatScreen.class, DeathScreen.class, ConfirmScreen.class, ProgressScreen.class,
                //? if <1.21.1 {
                /*GenericDirtMessageScreen.class,
                *///?} else {
                GenericMessageScreen.class,
                //?}
                //? if <26.1 {
                ReceivingLevelScreen.class
                //?} else {
                /*LevelLoadingScreen.class
                *///?}
        )) {
            assertTrue(CandlelitApi.matches(root), root.getName());
        }
        for (Class<?> screen : List.of(TitleScreen.class, ConnectScreen.class, DisconnectedScreen.class,
                AlertScreen.class, ErrorScreen.class)) {
            assertFalse(CandlelitApi.matches(screen), screen.getName());
        }
        assertFalse(CandlelitApi.matches(SkinCustomizationScreen.class)); // Inherits exclusion through routing instead.
        assertFalse(CandlelitApi.matches(Screen.class));
    }
    @Test void matchesBuiltInPackagePrefixes() {
        for (String name : List.of(
                "me.shedaniel.clothconfig2.gui.ConfigScreen",
                "eu.midnightdust.lib.config.MidnightConfigScreen",
                "dev.isxander.yacl3.gui.YACLScreen",
                "net.irisshaders.iris.gui.screen.ShaderPackScreen",
                "net.irisshaders.iris.gui.screen.OtherScreen",
                "net.coderbot.iris.gui.screen.ShaderPackScreen",
                "net.coderbot.iris.gui.screen.OtherScreen")) {
            assertTrue(ScreenExclusions.matchesName(name), name);
        }
        for (String name : List.of(
                "com.terraformersmc.modmenu.gui.ModsScreen",
                "eu.midnightdusty.ConfigScreen",
                "net.irisshaders.iris.guide.Screen",
                "net.coderbot.iris.guide.Screen")) {
            assertFalse(ScreenExclusions.matchesName(name), name);
        }
        assertTrue(CandlelitApi.matches(CandlelitConfig.class)); // Inherits MidnightConfig's package exclusion.
    }
    @Test void matchesRegisteredClassAndSubclass() {
        assertFalse(CandlelitApi.matches(Custom.class));
        CandlelitApi.excludeScreen(Custom.class);
        assertTrue(CandlelitApi.matches(Child.class));
        assertFalse(CandlelitApi.matches(String.class));
    }
    @Test void matchesMetadataClassNamesAndSubclass() {
        CandlelitApi.registerMetadata(List.of(Named.class.getName()));
        assertTrue(CandlelitApi.matches(NamedChild.class));
    }
    @Test void matchesUserPatterns() {
        var old = CandlelitConfig.excludedScreens;
        try {
            for (String pattern : List.of(UserExcluded.class.getName(), "net.rasanovum.candlelit.api.*", " UserExcluded ")) {
                CandlelitConfig.excludedScreens = List.of(pattern);
                assertTrue(CandlelitApi.matches(UserExcluded.class));
                assertFalse(CandlelitApi.matches(String.class));
            }
            CandlelitConfig.excludedScreens = List.of("net.rasanovum.candlelit.apiX.*");
            assertFalse(CandlelitApi.matches(UserExcluded.class));
        } finally { CandlelitConfig.excludedScreens = old; }
    }
}
