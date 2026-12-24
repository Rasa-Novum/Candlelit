plugins { id("net.neoforged.moddev.legacyforge"); id("me.modmuss50.mod-publish-plugin"); `maven-publish`; `java-library` }
apply(from = rootProject.file("gradle/common.gradle.kts"))
legacyForge {
    version = "${property("deps.minecraft")}-${property("deps.forge_version")}"
    addModdingDependenciesTo(sourceSets.test.get())
    parchment {
        minecraftVersion = property("deps.minecraft").toString()
        mappingsVersion = property("deps.parchment").toString()
    }
    runs { register("client") { client() } }
    mods { register("candlelit") { sourceSet(sourceSets.main.get()) } }
}
mixin {
    add(sourceSets.main.get(), "candlelit.refmap.json")
    config("candlelit.mixins.json")
}
dependencies {
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}
sourceSets.main.get().output.dir(mapOf("builtBy" to tasks.named("compileJava")), layout.buildDirectory.dir("mixin"))
tasks.jar {
    manifest.attributes["MixinConfigs"] = "candlelit.mixins.json"
    exclude("*.mappings.tsrg")
    filesMatching("candlelit.refmap.json") { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }
}

