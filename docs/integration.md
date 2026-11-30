# Mod Integration

Candlelit automatically tints in-game screens and modded HUD overlays. Pause, options, chat, death, confirmation, progress, generic message and level-loading screens, common config-library screens (Cloth Config, MidnightLib, YACL), and Iris GUI screens, along with crosshair, chat, debug, and camera overlays, are excluded by default.
Screens opened from an excluded screen inherit its exclusion until gameplay resumes or a container screen starts a new route.

## Exclude Screens via Mod Metadata (No Dependency)

Any screen class listed in your mod metadata (along with its subclasses) will skip Candlelit tinting.

### Fabric (`fabric.mod.json`)

```json
{
  "custom": {
    "candlelit": {
      "excluded_screens": [
        "com.example.mod.client.MyCustomScreen"
      ]
    }
  }
}
```

### Forge / NeoForge (`META-INF/mods.toml` or `META-INF/neoforge.mods.toml`)

```toml
[modproperties.examplemod]
"candlelit.excluded_screens" = [
  "com.example.mod.client.MyCustomScreen"
]
```

## Java API (`CandlelitApi`)

If you depend on Candlelit, use `CandlelitApi` for runtime screen exclusions and tint sampling.

```java
import net.rasanovum.candlelit.api.CandlelitApi;
import net.rasanovum.candlelit.light.LightTint;

// Exclude a screen class (and subclasses) at runtime
CandlelitApi.excludeScreen(MyCustomScreen.class);
CandlelitApi.excludeScreenClassName("com.example.mod.client.MyCustomScreen");

// Check whether a screen is excluded
boolean excluded = CandlelitApi.isExcluded(screen);

// Sample the current smoothed world-light tint for custom renderers
LightTint tint = CandlelitApi.samplePlayerTint();
int tintedColor = tint.tintArgb(0xFFFFFFFF); // or use tint.red(), tint.green(), tint.blue()
```

Users can also exclude screens in Candlelit's config (`excludedScreens`) using simple class names, fully qualified class names, or package wildcards (`com.example.mod.gui.*`).
