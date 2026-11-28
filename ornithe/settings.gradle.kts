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

// This is a standalone Gradle build for the Minecraft 1.8.9 Ornithe (Fabric Loader) port.
// It is NOT a part of the Stonecutter multi-version build in the repository root,
// because 1.8.9 requires Java 8 and an entirely different (Feather-mapped) codebase.
// Run Gradle from this directory: "cd ornithe && ./gradlew build"

// Plugins.
pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") // Fabric.
        maven("https://maven.ornithemc.net/releases") // Ornithe.
        maven("https://maven.ornithemc.net/snapshots") // Ornithe.
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// Project.
rootProject.name = "In-Game Account Switcher (Ornithe 1.8.9)"
