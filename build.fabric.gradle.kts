plugins { id("fabric-loom"); `maven-publish`; `java-library` }
apply(from = rootProject.file("gradle/common.gradle.kts"))
val mc = property("deps.minecraft").toString()
val modern = mc.startsWith("26.")
// Metal Upscaler's redirect requires MixinExtras 0.5.5 in Axon. Keep the
// release compiler on the target's original single-At Mixin API.
val loaderVersion = if (mc == "1.20.1" && providers.environmentVariable("AXON_LAUNCH_PLAN").isPresent)
    "0.19.5" else property("deps.fabric_loader")
dependencies {
    val dependency = if (modern) "implementation" else "modImplementation"
    val fabricApi = "net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}"
    add(dependency, fabricApi)
    include(fabricApi)
    minecraft("com.mojang:minecraft:$mc")
    if (!modern) "mappings"(loom.officialMojangMappings())
    add(if (modern) "implementation" else "modImplementation", "net.fabricmc:fabric-loader:$loaderVersion")
}
