# Testing the 1.20.1 Fabric HUD

Select Candlelit in Axon and launch only `1.20.1-fabric`. Axon injects its companion
and remaps the local jars. Each pack has its own game directory in
`versions/1.20.1-fabric/packs/<id>`. Regular Gradle runs ignore these packs.

| Pack | Local setup |
| --- | --- |
| `hud-gl` | No Metal Upscaler. Works with an empty common directory. |
| `hud-metal-off` | Metal Upscaler and Fixes installed, with Fixes disabling scaling at startup. |
| `hud-metal` | Metal Upscaler enabled. Fixes is optional. |

Put optional shared jars such as Sodium, Iris and BetterF3 in `.axon/mods/common/`.
For both Metal packs, put the Fabric 1.20.1 Metal Upscaler 0.6.0 jar in
`.axon/mods/metal/`. To include Metal Upscaler Fixes, run this from the project root.

```powershell
python .axon/prepare-fixes.py "C:\path\to\metalupscalerfixes-0.2.0+mc1.20.1.jar"
```

The helper adds the named field descriptor missing from the Fixes mixin in
an ignored dev copy. The input jar stays unchanged. Use the original jar in
production. The two Metal packs set `enabled` on each launch.

For a repeatable scene, launch with a fresh flat save and seed 1001. Set
`/time set midnight`, switch to survival, enable F3 and compare a stationary
hotbar before and after `/setblock ~2 ~ ~ torch`. Walk past the torch.
When testing frame generation check the Metal log for HUD diversion and
active presentation. Axon captures Minecraft's main target, which can omit
the shared HUD or appear black during D3D12 presentation.
