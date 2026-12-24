import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.ReleaseType
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.jvm.tasks.Jar

plugins {
    id("dev.kikugie.stonecutter")
    id("fabric-loom") version "1.17.20" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.147" apply false
    id("me.modmuss50.mod-publish-plugin") version "2.2.1" apply false
}
stonecutter.active("1.21.1-fabric")
stonecutter {
    parameters {
        constants.put("fabric", node.metadata.project.endsWith("-fabric"))
        constants.put("forge", node.metadata.project.endsWith("-forge"))
        constants.put("neoforge", node.metadata.project.endsWith("-neoforge"))
    }
}

subprojects {
    pluginManager.withPlugin("me.modmuss50.mod-publish-plugin") {
        afterEvaluate {
            val mc = property("deps.minecraft").toString()
            val loader = property("deps.loader").toString()
            val modern = mc.startsWith("26.")
            val loaderLabel = when (loader) {
                "neoforge" -> "NeoForge"
                "fabric" -> "Fabric"
                "forge" -> "Forge"
                else -> loader
            }
            extensions.configure<ModPublishExtension> {
                file.set(when {
                    loader == "fabric" && !modern -> tasks.named<AbstractArchiveTask>("remapJar").flatMap { it.archiveFile }
                    loader == "forge" -> tasks.named<AbstractArchiveTask>("reobfJar").flatMap { it.archiveFile }
                    else -> tasks.named<Jar>("jar").flatMap { it.archiveFile }
                })
                displayName.set("Candlelit ${project.version} ($mc $loaderLabel)")
                version.set("${project.version}+$mc-$loader")
                changelog.set(providers.provider {
                    val f = rootProject.file("CHANGELOG.md")
                    if (f.exists()) f.readText().trim() else ""
                })
                type.set(if (project.version.toString().contains("-")) ReleaseType.BETA else ReleaseType.STABLE)
                modLoaders.add(loader)
                dryRun.set(providers.gradleProperty("publish.dryRun").map(String::toBoolean).orElse(false))

                val modrinthId = findProperty("publish.modrinth_id")?.toString()?.trim().orEmpty()
                if (modrinthId.isNotEmpty()) {
                    modrinth {
                        projectId.set(modrinthId)
                        accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
                        minecraftVersions.add(mc)
                    }
                }
                val curseforgeId = findProperty("publish.curseforge_id")?.toString()?.trim().orEmpty()
                if (curseforgeId.isNotEmpty()) {
                    curseforge {
                        projectId.set(curseforgeId)
                        accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
                        minecraftVersions.add(mc)
                        client.set(true)
                        server.set(false)
                    }
                }
            }
        }
    }
}
