plugins {
    id("dev.architectury.loom") version Versions.Mod.architecturyLoom
    id("architectury-plugin") version Versions.Mod.architecturyPlugin
}

dependencies {
    shadedApi(project(":common:implementation:base"))

    compileOnly("net.fabricmc:sponge-mixin:${Versions.Mod.mixin}")
    compileOnly("io.github.llamalad7:mixinextras-common:${Versions.Mod.mixinExtras}")

    implementation(project(path = ":platforms:mixin-common", configuration = "namedElements")) { isTransitive = false }

    minecraft("com.mojang:minecraft:${Versions.Mod.minecraft}")
    mappings(loom.layered {
        mappings("net.fabricmc:yarn:${Versions.Mod.yarn}:v2")
        mappings("dev.architectury:yarn-mappings-patch-neoforge:${Versions.Mod.yarnMappingsPatchNeoForge}")
    })

    compileOnly("org.incendo", "cloud-core", Versions.Libraries.cloud)
    compileOnly("org.incendo", "cloud-brigadier", Versions.Fabric.cloud)
}

loom {
    accessWidenerPath.set(project(":platforms:mixin-common").file("src/main/resources/terra.accesswidener"))

    mixin {
        useLegacyMixinAp.set(false)
    }
}

tasks {
    remapJar {
        inputFile.set(shadowJar.get().archiveFile)
    }
}

architectury {
    common("fabric", "neoforge")
    minecraft = Versions.Mod.minecraft
}