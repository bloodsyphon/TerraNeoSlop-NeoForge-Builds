plugins {
    id("dev.architectury.loom") version Versions.Mod.architecturyLoom
    id("architectury-plugin") version Versions.Mod.architecturyPlugin
}

loom {
    accessWidenerPath.set(file("src/main/resources/terra.accesswidener"))

    mixin {
        useLegacyMixinAp.set(false)
    }
}

dependencies {
    shadedApi(project(":common:implementation:base"))

    compileOnly("net.fabricmc:sponge-mixin:${Versions.Mod.mixin}")

    minecraft("com.mojang:minecraft:${Versions.Mod.minecraft}")
    mappings(loom.layered {
        mappings("net.fabricmc:yarn:${Versions.Mod.yarn}:v2")
        mappings("dev.architectury:yarn-mappings-patch-neoforge:${Versions.Mod.yarnMappingsPatchNeoForge}")
    })
}

architectury {
    common("fabric", "neoforge")
    minecraft = Versions.Mod.minecraft
}

