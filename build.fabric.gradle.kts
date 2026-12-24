plugins { id("fabric-loom"); id("me.modmuss50.mod-publish-plugin"); `maven-publish`; `java-library` }
apply(from = rootProject.file("gradle/common.gradle.kts"))
val mc = property("deps.minecraft").toString()
val modern = mc.startsWith("26.")
dependencies {
    val dependency = if (modern) "implementation" else "modImplementation"
    val fabricApi = "net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}"
    add(dependency, fabricApi)
    include(fabricApi)
    minecraft("com.mojang:minecraft:$mc")
    if (!modern) "mappings"(loom.officialMojangMappings())
    add(if (modern) "implementation" else "modImplementation", "net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
}
