package org.polyfrost.crashpatch

import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Path

object CrashPatchConstants {

    const val ID = "crashpatch"
    const val NAME = "CrashPatch"
    const val CONNECTION_STUCK_WARNING = "If Minecraft is stuck on this screen, please force close the game and go to https://discord.gg/polyfrost for support."
    val VERSION: String by lazy { FabricLoader.getInstance().getModContainer(ID).orElseThrow().metadata.version.friendlyString }

    val gameDirectory: Path by lazy { FabricLoader.getInstance().gameDir }

    @JvmField
    var recoveredFromCrash = false

}
