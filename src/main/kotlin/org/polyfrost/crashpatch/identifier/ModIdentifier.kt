package org.polyfrost.crashpatch.identifier

import net.minecraft.CrashReport
import org.apache.logging.log4j.LogManager
import org.polyfrost.crashpatch.CrashPatchConstants
import org.polyfrost.crashpatch.client.crashes.LogScanner
//? if > 1.8.9 {
import fudge.notenoughcrashes.stacktrace.ModIdentifier as NECModIdentifier
import java.util.Collections
import java.util.IdentityHashMap
//?} else {
/*import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.metadata.ModOrigin
import java.nio.file.Paths
*///?}

object ModIdentifier {

    private val LOGGER = LogManager.getLogger("${CrashPatchConstants.NAME} / Mod Identifier")

    private val identifying = ThreadLocal.withInitial { false }

    fun identifyFromStacktrace(crashReport: CrashReport, e: Throwable?): ModMetadata? {
        if (identifying.get()) return null
        identifying.set(true)
        return try {
            synchronized(this) {
                //? if > 1.8.9 {
                NECModIdentifier.getSuspectedModsOf(crashReport)?.map { mod ->
                    ModMetadata(
                        mod.id(),
                        mod.name()
                    )
                }?.let(::culpritOf)
                //?} else
                //identifyFromClasses(e)
            } ?: LogScanner.modFromMixinError(e)
        } catch (t: Throwable) {
            LOGGER.warn("Failed to identify suspected mod from crash report", t)
            LogScanner.modFromMixinError(e)
        } finally {
            identifying.set(false)
        }
    }

    //? if > 1.8.9 {
    // These wrap the game loop, so they are on the stack of every crash inside it
    private val WRAPPERS = setOf("notenoughcrashes", "hotwire", CrashPatchConstants.ID)

    // On the stack of most crashes without causing them
    private val BYSTANDERS = WRAPPERS + setOf("minecraft", "java", "fabricloader", "mixinextras")

    /** The distinct frames of [thrown], root cause first. Kotlin's own frames are left out: they only relay a caller's mistake. */
    @JvmStatic
    fun framesOf(thrown: Throwable): Set<StackTraceElement> {
        val seen = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
        fun rootFirst(top: Throwable): List<Throwable> {
            val chain = generateSequence(top) { it.cause }.takeWhile(seen::add).toList()
            return chain.asReversed() + chain.flatMap { it.suppressedExceptions }.flatMap(::rootFirst)
        }
        return rootFirst(thrown).flatMap { it.stackTrace.asList() }.filterNot { it.className.startsWith("kotlin.") }.toSet()
    }

    /** Picks from suspects in stack order. A wrapper is only blamed when its own code comes first. */
    internal fun culpritOf(suspects: List<ModMetadata>): ModMetadata? {
        val first = suspects.firstOrNull()
        if (first?.id in WRAPPERS) return first
        return suspects.firstOrNull { it.id !in BYSTANDERS } ?: first
    }
    //?}

    //? if = 1.8.9 {
    /*private fun identifyFromClasses(e: Throwable?): ModMetadata? {
        val mods = FabricLoader.getInstance().allMods
            .filter { it.origin.kind == ModOrigin.Kind.PATH && it.metadata.id != "minecraft" && it.metadata.id != "java" }
        return e?.stackTrace?.take(4)?.filterNot { it.className.startsWith("org.spongepowered.asm.mixin.") }?.firstNotNullOfOrNull { frame ->
            val location = try {
                Class.forName(frame.className, false, ModIdentifier::class.java.classLoader)
                    .protectionDomain?.codeSource?.location?.toURI()?.let(Paths::get)?.toAbsolutePath()
            } catch (_: Throwable) {
                null
            } ?: return@firstNotNullOfOrNull null
            mods.firstOrNull { mod -> mod.origin.paths.any { it.toAbsolutePath() == location } }
                ?.let { ModMetadata(it.metadata.id, it.metadata.name) }
        }
    }
    *///?}
}
