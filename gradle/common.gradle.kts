import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.language.jvm.tasks.ProcessResources

apply(from = rootProject.file("gradle/rosetta-repositories.gradle.kts"))

val mc = property("deps.minecraft").toString()
val loader = property("deps.loader").toString()
val javaVersion = property("java_version").toString().toInt()
val modern = mc.startsWith("26.")
group = "net.rasanovum"
version = property("mod.version").toString()
configure<BasePluginExtension> { archivesName.set("candlelit-${project.name}") }
repositories {
    mavenCentral()
    maven("https://maven.parchmentmc.org")
}
configure<JavaPluginExtension> {
    toolchain.languageVersion.set(JavaLanguageVersion.of(if (javaVersion == 17) 21 else if (javaVersion == 25) 26 else 21))
    withSourcesJar()
}
tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
    options.encoding = "UTF-8"
}
tasks.named<ProcessResources>("processResources") {
    val mixins = if (modern) listOf("ScreenMixin", "GuiNodeMixin", "GuiStateMixin", "GuiRendererMixin") else
        listOf("ScreenMixin", "ShaderColorMixin", "LightTextureAccessor") + if (mc in listOf("1.18.2", "1.19.2")) listOf("LegacyScreenRenderMixin") else emptyList()
    val configuredMixins = mixins + listOf("ScreenRoutingMixin", "GameRendererHudMixin", "HudMixin", "ChatMixin", "DebugOverlayMixin") + (if (loader == "forge") listOf("ForgeHudMixin") else emptyList()) + if (mc == "1.18.2") listOf("ImmediateShaderColorMixin") else emptyList()
    val values = mapOf(
        "version" to project.version,
        "rosetta" to project.property("deps.rosetta"),
        "packFormat" to when (mc) { "1.18.2" -> 8; "1.19.2" -> 9; else -> 15 },
        "minecraft" to mc,
        "java" to javaVersion,
        "forgeLoader" to (findProperty("deps.forge_version")?.toString()?.substringBefore('.') ?: "47"),
        "iconProperty" to if (mc in setOf("26.2", "26.3")) "iconFile" else "logoFile",
        "mixins" to configuredMixins.joinToString(",") { "\"$it\"" },
        "refmap" to if (loader == "forge") "\"refmap\":\"candlelit.refmap.json\"," else ""
    )
    inputs.properties(values)
    filesMatching(listOf("fabric.mod.json", "META-INF/*.toml", "candlelit.mixins.json")) { expand(values) }
    if (loader == "forge") filesMatching("pack.mcmeta") { expand(values) }
    else exclude("pack.mcmeta")
    if (loader != "fabric") exclude("fabric.mod.json")
    if (loader != "forge") exclude("META-INF/mods.toml")
    if (loader != "neoforge") exclude("META-INF/neoforge.mods.toml")
}
dependencies {
    val rosettaVersion = project.property("deps.rosetta")
    val development = if (loader == "forge" || loader == "fabric" && !modern) "modImplementation" else "implementation"
    val bundling = if (loader == "fabric") "include" else "jarJar"
    for (module in listOf("rosetta", "rosetta-config")) {
        val coordinate = "net.rasanovum.rosetta:$module-${project.name}:$rosettaVersion"
        add(development, coordinate)
        add(bundling, coordinate)
    }
    if (loader == "forge") {
        add(development, "net.rasanovum.rosetta:midnightlib-${project.name}:$rosettaVersion")
    }
    add("testImplementation", "org.junit.jupiter:junit-jupiter:5.11.4")
    add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher:1.11.4")
}
tasks.withType<Test>().configureEach { useJUnitPlatform() }
tasks.named<Jar>("jar") { from(rootProject.file("LICENSE")) }
// The published mod is self-contained; runtime dependencies are already nested in its jar.
// Keep them on development classpaths, not on the outgoing Maven variants.
configurations.named("runtimeElements") { setExtendsFrom(emptyList()) }
configure<PublishingExtension> {
    publications.create<MavenPublication>("mod") {
        artifactId = "candlelit-${project.name}"
        from(components["java"])
    }
    repositories { maven { name = "local"; url = rootProject.layout.buildDirectory.dir("maven-repository").get().asFile.toURI() } }
}
