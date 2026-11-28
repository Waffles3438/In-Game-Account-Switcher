/*
 * In-Game Account Switcher is a third-party mod for Minecraft Java Edition that
 * allows you to change your logged in account in-game, without restarting it.
 *
 * Copyright (C) 2015-2022 The_Fireplace
 * Copyright (C) 2021-2026 VidTu
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>
 */

// This is the Ornithe (Fabric Loader for old versions) buildscript for Minecraft 1.8.9.
// See "settings.gradle.kts" for why this is a standalone build.

import net.fabricmc.loom.task.RunGameTask

// Plugins.
plugins {
    id("java")
    id("fabric-loom") version "1.19.3"
    id("ploceus") version "1.19.2"
}

// Language. Minecraft 1.8.9 ships with (and mostly runs on) Java 8.
java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

// Metadata.
group = "ru.vidtu.ias"
base.archivesName = "IAS"
version = "${version}+1.8.9-ornithe"
description = "Allows you to change which account you are signed in to in-game without restarting Minecraft."

loom {
    // Use debug logging config.
    log4jConfigs.setFrom(rootDir.resolve("../dev/log4j2.xml"))

    // Set up runs.
    runs {
        named("client") {
            runDirectory = rootDir.resolve("../run/1.8.9-ornithe")
        }
        remove(findByName("server"))
    }
}

// Make the game run with Java 8.
tasks.withType<RunGameTask> {
    javaLauncher = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(8) }
}

// Dependencies.
dependencies {
    // Annotations.
    compileOnly("org.jspecify:jspecify:1.0.1")
    compileOnly("org.jetbrains:annotations:26.1.0")
    compileOnly("com.google.errorprone:error_prone_annotations:2.52.0")

    // Minecraft and mappings.
    minecraft("com.mojang:minecraft:${property("minecraft")}")
    mappings(ploceus.featherMappings("${property("feather_build")}"))

    // Fabric Loader.
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader")}")

    // Mod Menu (Ornithe port). Optional, compile-only. Its OSL dependencies are not needed to compile.
    modCompileOnly("com.terraformersmc:modmenu:${property("modmenu")}") {
        isTransitive = false
    }
}

// The vanilla 1.8.9 launcher profile ships Gson 2.2.4 and Log4j 2.0-beta9, without SLF4J.
// The development environment has newer versions, so compile against the old ones
// to make sure that no API unavailable in the real game is used.
configurations.named("compileClasspath") {
    exclude(group = "org.slf4j")
    exclude(group = "org.apache.logging.log4j", module = "log4j-slf4j2-impl")
    resolutionStrategy {
        force("com.google.code.gson:gson:2.2.4")
        force("org.apache.logging.log4j:log4j-api:2.0-beta9")
        force("org.apache.logging.log4j:log4j-core:2.0-beta9")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 8
    // The "classfile" warnings come from the Java 6 Minecraft class files with Java 8 attributes.
    options.compilerArgs.addAll(listOf("-g", "-Xlint:all", "-Xlint:-options", "-Xlint:-classfile"))
}

// Shared resources from the main (multi-version) project.
// Not named "sharedResources": that name resolves to a different (empty) value inside task configuration blocks.
val iasSharedResources = rootDir.resolve("../src/main/resources").normalize()

// Minecraft 1.8.9 reads "lang/<code>.lang" files with "key=value" lines and
// mixed-case language codes (e.g., "en_US"), not JSON files like modern versions.
// Convert the shared JSON translations, so they stay the only source of truth.
val generateLang = tasks.register("generateLang") {
    val input = iasSharedResources.resolve("assets/ias/lang")
    val output = layout.buildDirectory.dir("generated/lang")
    inputs.dir(input)
    outputs.dir(output)
    doLast {
        val target = output.get().asFile.resolve("assets/ias/lang")
        target.deleteRecursively()
        target.mkdirs()
        input.listFiles { file -> file.extension == "json" }!!.forEach { file ->
            @Suppress("UNCHECKED_CAST")
            val json = groovy.json.JsonSlurper().parse(file, "UTF-8") as Map<String, Any?>
            val parts = file.nameWithoutExtension.split('_', limit = 2)
            val code = if (parts.size == 2) "${parts[0]}_${parts[1].uppercase()}" else file.nameWithoutExtension
            val text = json.entries.joinToString(separator = "\n", postfix = "\n") { (key, value) ->
                val line = "$value"
                require('\n' !in line && '\r' !in line) { "Multi-line translation '$key' in $file is not supported by 1.8.9." }
                "$key=$line"
            }
            target.resolve("$code.lang").writeText(text, Charsets.UTF_8)
        }
    }
}
sourceSets.main {
    resources.srcDir(generateLang)
}

// Shared icons, textures, and the authentication page.
tasks.named<ProcessResources>("processResources") {
    from(iasSharedResources) {
        include("ias.png", "ias_auth.html", "assets/ias/textures/gui/sprite.png")
    }
}

tasks.withType<ProcessResources>().configureEach {
    filteringCharset = "UTF-8"

    inputs.property("version", version)
    val contributors = "${findProperty("contributors")}"
        .split(',')
        .map { it.trim() }
        .joinToString("\", \"")
    inputs.property("contributors", contributors)

    filesMatching(listOf("fabric.mod.json")) {
        expand(inputs.properties)
    }
}

tasks.withType<Jar>().configureEach {
    from(rootDir.resolve("../LICENSE"))
    from(rootDir.resolve("../NOTICE"))
    exclude("**/package-info.class")

    // Used by the User-Agent and the remote disabling check.
    manifest {
        attributes("Implementation-Version" to project.version)
    }
}
