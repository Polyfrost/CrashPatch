@file:OptIn(ExperimentalOneConfigUiApi::class)

package org.polyfrost.crashpatch.client.utils

import net.minecraft.client.gui.screens.DisconnectedScreen
import net.minecraft.client.gui.screens.Screen
import org.polyfrost.crashpatch.client.CrashPatchConfig
import org.polyfrost.crashpatch.client.crashes.CrashScanner
import org.polyfrost.crashpatch.client.gui.CrashUI
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.platform.OneConfigScreens

object DisconnectedScreenHook {
    /**
     * Shows CrashPatch's screen in place of a disconnect screen with known solutions.
     *
     * @return whether CrashPatch's screen replaced [screen].
     */
    @JvmStatic
    fun onScreenDisplayed(screen: Screen?): Boolean {
        if (screen is DisconnectedScreen && CrashPatchConfig.disconnectCrashPatch) {
            val reason = reason(screen)
            val scan = CrashScanner.scan(reason, true)
            if (scan != null && scan.solutions.size > 1) {
                val ui = CrashUI(reason, null, reason, CrashUI.GuiType.DISCONNECT).create()
                OneConfigScreens.display(ui)
                return OneConfigScreens.current() === ui
            }
        }
        return false
    }

    private fun reason(screen: DisconnectedScreen): String {
        //? if > 1.8.9 {
        return screen.details.reason.string
        //?} else
        //return screen.reason.string
    }
}
