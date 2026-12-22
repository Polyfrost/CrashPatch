pluginManagement {
    repositories {
        mavenCentral()
        val local = mavenLocal()
        val polyfrostReleases = maven("https://repo.polyfrost.org/releases") { name = "PolyfrostReleases" }
        val polyfrostSnapshots = maven("https://repo.polyfrost.org/snapshots") { name = "PolyfrostSnapshots" }
        exclusiveContent {
            forRepositories(local, polyfrostReleases, polyfrostSnapshots)
            filter { includeGroupAndSubgroups("org.polyfrost") }
        }
        exclusiveContent {
            forRepository { maven("https://maven.fabricmc.net/") { name = "FabricMC" } }
            filter { includeGroupAndSubgroups("net.fabricmc") }
        }
        exclusiveContent {
            forRepository { maven("https://maven.ornithemc.net/releases") { name = "OrnitheMC" } }
            filter {
                includeGroupAndSubgroups("net.ornithemc")
                includeGroup("io.github.gaming32")
            }
        }
        exclusiveContent {
            forRepository { maven("https://maven.kikugie.dev/releases") { name = "KikuGie" } }
            filter { includeGroup("dev.kikugie") }
        }
        exclusiveContent {
            forRepository { maven("https://maven.kikugie.dev/snapshots") { name = "KikuGieSnapshots" } }
            filter { includeGroup("dev.kikugie.fletching-table") }
        }
        exclusiveContent {
            forRepository { gradlePluginPortal() }
            filter {
                includeGroup("me.modmuss50")
                includeGroup("net.ltgt.gradle")
                includeGroup("org.jetbrains.intellij.plugins")
                includeGroup("org.gradle.toolchains")
                includeGroup("gradle.plugin.org.jetbrains.gradle.plugin.idea-ext")
            }
        }
    }
}

plugins {
    id("org.polyfrost.mod.settings") version "0.1.0-SNAPSHOT"
}
