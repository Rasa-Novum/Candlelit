plugins { id("net.neoforged.moddev"); id("me.modmuss50.mod-publish-plugin"); `maven-publish`; `java-library` }
apply(from = rootProject.file("gradle/common.gradle.kts"))
neoForge {
    version = property("deps.neoforge_version").toString()
    addModdingDependenciesTo(sourceSets.test.get())
    if (project.name.startsWith("1.")) parchment {
        minecraftVersion = property("deps.minecraft").toString()
        mappingsVersion = property("deps.parchment").toString()
    }
    runs { register("client") { client() } }
    mods { register("candlelit") { sourceSet(sourceSets.main.get()) } }
}
