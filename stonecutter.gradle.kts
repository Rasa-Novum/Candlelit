plugins {
    id("dev.kikugie.stonecutter")
    id("fabric-loom") version "1.17.20" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.147" apply false
}
stonecutter.active("1.21.1-fabric")
stonecutter {
    parameters {
        constants.put("fabric", node.metadata.project.endsWith("-fabric"))
        constants.put("forge", node.metadata.project.endsWith("-forge"))
        constants.put("neoforge", node.metadata.project.endsWith("-neoforge"))
    }
}
