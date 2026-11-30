import java.util.*

plugins {
    id("dev.architectury.loom-no-remap") version Versions.Mod.architecturyLoom
    id("architectury-plugin") version Versions.Mod.architecturyPlugin
}

architectury {
    platformSetupLoomIde()
    loader("neoforge")
}

dependencies {
    shadedApi(project(":common:implementation:base"))

    implementation(project(":platforms:mixin-common")) { isTransitive = false }
    "developmentNeoForge"(project(":platforms:mixin-common")) { isTransitive = false }
    shaded(project(path = ":platforms:mixin-common", configuration = "transformProductionNeoForge")) { isTransitive = false }
    implementation(project(":platforms:minecraft-common")) { isTransitive = false }
    "developmentNeoForge"(project(":platforms:minecraft-common")) { isTransitive = false }
    shaded(project(path = ":platforms:minecraft-common", configuration = "transformProductionNeoForge")) { isTransitive = false }
    implementation(project(":platforms:mixin-lifecycle")) { isTransitive = false }
    "developmentNeoForge"(project(":platforms:mixin-lifecycle")) { isTransitive = false }
    shaded(project(path = ":platforms:mixin-lifecycle", configuration = "transformProductionNeoForge")) { isTransitive = false }

    minecraft("com.mojang:minecraft:${Versions.Mod.minecraft}")

    add("neoForge", "net.neoforged:neoforge:${Versions.NeoForge.neoforge}")

    implementation("org.incendo:cloud-neoforge:${Versions.NeoForge.cloud}")
    include("org.incendo:cloud-neoforge:${Versions.NeoForge.cloud}")
}

loom {
    accessWidenerPath.set(project(":platforms:mixin-common").file("src/main/resources/terra.accesswidener"))

    // Minecraft 26.x is unobfuscated: no remapJar, the shaded jar is the release jar.
    nestJars(tasks.shadowJar, configurations.include)
}

addonDir(project.file("./run/config/Terra/addons"), tasks.named("configureLaunch").get())

tasks {
    jar {
        archiveClassifier.set("dev")
    }

    shadowJar {
        archiveClassifier.set("")
        archiveFileName.set("${rootProject.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }}-neoforge-${project.version}.jar")
        // NeoForge provides SLF4J/annotations on its module path, and JiJ'd cloud-neoforge provides cloud + geantyref.
        exclude("org/slf4j/**")
        exclude("org/incendo/cloud/**")
        exclude("io/leangen/geantyref/**")
        exclude("com/google/errorprone/**")
        exclude("org/checkerframework/**")
    }

    withType<JavaCompile>().configureEach {
        options.release = 25
    }
}
