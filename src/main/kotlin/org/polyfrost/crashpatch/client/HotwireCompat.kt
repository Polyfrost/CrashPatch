@file:OptIn(ExperimentalOneConfigUiApi::class)

package org.polyfrost.crashpatch.client

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.CrashReport
//? if > 1.8.9 {
import net.minecraft.ReportType
import net.minecraft.ReportedException
//? if >=1.21.11 {
import net.minecraft.util.Util
//?} else {
/*import net.minecraft.Util
*///?}
//?}
import org.apache.logging.log4j.LogManager
import org.polyfrost.crashpatch.CrashPatchConstants
import org.polyfrost.crashpatch.client.crashes.LogScanner
import org.polyfrost.crashpatch.client.gui.CrashUI
import org.polyfrost.crashpatch.hooks.CrashReportHook
import org.polyfrost.oneconfig.api.platform.v1.Platform
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

object HotwireCompat {
    private const val KEPT = 8
    private val LOGGER = LogManager.getLogger("${CrashPatchConstants.NAME} / Hotwire")

    private val recent = ArrayDeque<CrashReport>()
    private val unmatched = ArrayDeque<Pair<String, List<String>>>()
    private val waiting = ArrayDeque<CrashUI>()

    @Volatile
    private var installed = false

    fun install() {
        //? if > 1.8.9 {
        if (!FabricLoader.getInstance().isModLoaded("hotwire")) return
        try {
            HotwireListener.register()
            installed = true
        } catch (e: LinkageError) {
            LOGGER.warn("Hotwire is installed but its API is incompatible, skipping integration", e)
        }
        //?}
    }

    @JvmStatic
    @Synchronized
    fun noteReport(report: CrashReport) {
        if (!installed) return
        val off = unmatched.firstOrNull { matches(it.first, report) }
        if (off != null) {
            unmatched.remove(off)
            show(report, off.second)
            return
        }
        recent.addFirst(report)
        if (recent.size > KEPT) recent.removeLast()
    }

    @Synchronized
    fun onCrashOff(message: String, modIds: List<String>) {
        val names = modIds.map { id ->
            FabricLoader.getInstance().getModContainer(id).map { it.metadata.name }.orElse(id)
        }
        val report = recent.firstOrNull { matches(message, it) }
        if (report == null) {
            unmatched.addFirst(message to names)
            if (unmatched.size > KEPT) unmatched.removeLast()
            return
        }
        recent.remove(report)
        show(report, names)
    }

    fun showWaiting() {
        if (CrashUI.currentUI != null) return
        val ui = waiting.removeFirstOrNull() ?: return
        Platform.screen().display(ui.create(), 1)
    }

    private fun matches(message: String, report: CrashReport): Boolean {
        //? if > 1.8.9 {
        return message.contains(report.exception.toString()) ||
            message.contains("${ReportedException::class.java.name}: ${report.title}")
        //?} else {
        /*return false
        *///?}
    }

    private fun show(report: CrashReport, names: List<String>) {
        //? if > 1.8.9 {
        mc.execute {
            val saved = report.saveFile
            if (saved == null) mc.fillReport(report)
            val text = report.getFriendlyReport(ReportType.CRASH)
            val file = saved ?: save(text)
            waiting.addLast(
                CrashUI(
                    text,
                    file?.toFile(),
                    LogScanner.refineSuspect((report as CrashReportHook).suspectedMod),
                    CrashUI.GuiType.NORMAL,
                    report.exception,
                    names,
                )
            )
            showWaiting()
        }
        //?}
    }

    //? if > 1.8.9 {
    private fun save(text: String): Path? {
        val file = mc.gameDirectory.toPath().resolve("crash-reports")
            .resolve("crash-${Util.getFilenameFormattedDateTime()}-client.txt")
        return try {
            Files.createDirectories(file.parent)
            Files.writeString(file, text)
        } catch (e: IOException) {
            LOGGER.error("Could not save the crash report Hotwire recovered from", e)
            null
        }
    }
    //?}
}
