package org.polyfrost.crashpatch.client

import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.Button
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
//? if 1.8.9
//import org.polyfrost.oneconfig.api.config.v1.annotations.Info
//? if 1.8.9
//import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper
import java.net.URI

object CrashPatchConfig : Config("crashpatch.json", "/assets/crashpatch/crashpatch_dark.svg", "CrashPatch", Category.QOL) {

    // on newer versions NotEnoughCrashes catches the crashes and has its own settings for this
    //? if 1.8.9 {
    /*@Switch(
        title = "Catch crashes during gameplay",
        description = "Catch crashes whilst in-game, and prevent the game from closing",
        subcategory = "Patches"
    )
    var inGameCrashPatch = true

    @Switch(
        title = "Patch crashes during launch",
        description = "Catch crashes during initialization, & display a message.",
        subcategory = "Patches"
    )
    var initCrashPatch = true
    *///?}

    @Switch(
        title = "Display disconnection causes",
        description = "Display a message when a reason is found for a disconnect.",
        subcategory = "Patches"
    )
    var disconnectCrashPatch = true

    //? if 1.8.9 {
    /*@Info(
        title = "Warning",
        description = "It's recommended to leave the world after a few crashes, and outright quit the game if there are more; this is to avoid severe instability",
        subcategory = "Limits"
    )
    var ignored: Boolean = false

    @Slider(
        title = "Crashes Before Leaving World",
        description = "After this many crashes, CrashPatch takes you out of the world.",
        min = 1f,
        max = 20f,
        step = 1F,
        subcategory = "Limits"
    )
    var leaveLimit = 3

    @Slider(
        title = "Crashes Before Closing Game",
        description = "After this many crashes, CrashPatch closes the game.",
        min = 1f,
        max = 20f,
        step = 1F,
        subcategory = "Limits"
    )
    var crashLimit = 5

    init {
        addDependency("leaveLimit", "inGameCrashPatch")
        addDependency("crashLimit", "inGameCrashPatch")
    }
    *///?}

    @Dropdown(
        title = "Crash Log Site",
        description = "The website your crash log is uploaded to.",
        subcategory = "Logs"
    )
    var crashLogUploadMethod = UploadMethod.HASTEBIN

    @Button(
        title = "Polyfrost support",
        text = "Discord"
    )
    fun supportDiscord() {
        DesktopHelper.browse(URI.create("https://discord.gg/polyfrost"))
    }

    enum class UploadMethod(val text: String) {
        HASTEBIN("hst.sh"),
        MCLOGS("mclo.gs (Aternos)")
    }
}
