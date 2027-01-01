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
        title = "crashpatch.config.in-game-crash-patch",
        description = "crashpatch.config.in-game-crash-patch.description",
        subcategory = "crashpatch.config.category.patches"
    )
    var inGameCrashPatch = true

    @Switch(
        title = "crashpatch.config.init-crash-patch",
        description = "crashpatch.config.init-crash-patch.description",
        subcategory = "crashpatch.config.category.patches"
    )
    var initCrashPatch = true
    *///?}

    @Switch(
        title = "crashpatch.config.disconnect-crash-patch",
        description = "crashpatch.config.disconnect-crash-patch.description",
        subcategory = "crashpatch.config.category.patches"
    )
    var disconnectCrashPatch = true

    //? if 1.8.9 {
    /*@Info(
        title = "crashpatch.config.warning",
        description = "crashpatch.config.warning.description",
        subcategory = "crashpatch.config.category.limits"
    )
    var ignored: Boolean = false

    @Slider(
        title = "crashpatch.config.leave-limit",
        description = "crashpatch.config.leave-limit.description",
        min = 1f,
        max = 20f,
        step = 1F,
        subcategory = "crashpatch.config.category.limits"
    )
    var leaveLimit = 3

    @Slider(
        title = "crashpatch.config.crash-limit",
        description = "crashpatch.config.crash-limit.description",
        min = 1f,
        max = 20f,
        step = 1F,
        subcategory = "crashpatch.config.category.limits"
    )
    var crashLimit = 5
    *///?}

    @Dropdown(
        title = "crashpatch.config.crash-log-upload-method",
        description = "crashpatch.config.crash-log-upload-method.description",
        subcategory = "crashpatch.config.category.logs"
    )
    var crashLogUploadMethod = UploadMethod.HASTEBIN

    @Button(
        title = "crashpatch.config.support-discord",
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
