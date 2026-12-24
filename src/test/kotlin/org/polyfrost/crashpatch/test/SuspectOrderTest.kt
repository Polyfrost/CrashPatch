package org.polyfrost.crashpatch.test

//? if > 1.8.9 {
import fudge.notenoughcrashes.NotEnoughCrashes
import fudge.notenoughcrashes.fabric.platform.FabricPlatform
import fudge.notenoughcrashes.platform.NecPlatformStorage
import net.minecraft.CrashReport
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.crashpatch.CrashPatchConstants
import org.polyfrost.crashpatch.client.crashes.LogScanner
import org.polyfrost.crashpatch.identifier.ModIdentifier
import org.polyfrost.crashpatch.identifier.ModMetadata
import java.util.Objects
import fudge.notenoughcrashes.stacktrace.ModIdentifier as NECModIdentifier

class SuspectOrderTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setupEnvironment() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
            if (NecPlatformStorage.INSTANCE_SET_ONLY_BY_SPECIFIC_PLATFORMS_VERY_EARLY == null) {
                NecPlatformStorage.INSTANCE_SET_ONLY_BY_SPECIFIC_PLATFORMS_VERY_EARLY = FabricPlatform()
            }
        }
    }

    private val minecraft = frame(CrashReport::class.java, "getTitle")
    private val nec = frame(NotEnoughCrashes::class.java, "getLogger")
    private val crashPatch = frame(CrashPatchConstants::class.java, "getGameDirectory")
    private val crashPatchMixin = frame(
        CrashReport::class.java,
        CrashReport::class.java.declaredMethods.first { it.name.endsWith("afterPopulateEnvironment") }.name,
    )

    @Test
    fun `suspects follow the stack, mixins included`() {
        Assertions.assertEquals(listOf("minecraft", "notenoughcrashes", "crashpatch"), suspects(thrownFrom(minecraft, nec, crashPatchMixin)))
        Assertions.assertEquals(listOf("notenoughcrashes", "crashpatch", "minecraft"), suspects(thrownFrom(nec, crashPatchMixin, minecraft)))
    }

    @Test
    fun `the root cause comes before the exception wrapping it`() {
        Assertions.assertEquals(listOf("notenoughcrashes", "minecraft"), suspects(thrownFrom(minecraft, cause = thrownFrom(nec))))
    }

    @Test
    fun `CrashPatch comes first when its own code threw through a library`() {
        val jdk = frame(Objects::class.java, "requireNonNull")
        val kotlin = StackTraceElement("kotlin.collections.CollectionsKt", "first", null, 1)

        Assertions.assertEquals("crashpatch", suspects(thrownFrom(jdk, crashPatch, minecraft)).first())
        Assertions.assertEquals("crashpatch", suspects(thrownFrom(kotlin, crashPatchMixin, minecraft)).first())
        Assertions.assertEquals("crashpatch", culprit("crashpatch", "minecraft", "sodium"))
    }

    @Test
    fun `a cause cycle ends`() {
        val inner = thrownFrom(nec)
        val outer = thrownFrom(minecraft, cause = inner)
        inner.cause = outer

        Assertions.assertEquals(listOf(nec, minecraft), ModIdentifier.framesOf(outer).toList())
    }

    @Test
    fun `a mod only in a suppressed exception stays a suspect, after the main stack`() {
        val thrown = thrownFrom(minecraft, cause = thrownFrom(nec)).apply { addSuppressed(thrownFrom(crashPatch)) }
        Assertions.assertEquals(listOf("notenoughcrashes", "minecraft", "crashpatch"), suspects(thrown))
    }

    @Test
    fun `the closest mod is the culprit`() {
        Assertions.assertEquals("voxy", culprit("voxy", "sodium", "minecraft", "crashpatch"))
        Assertions.assertEquals("voxy", culprit("minecraft", "fabricloader", "crashpatch", "voxy"))
        Assertions.assertEquals("voxy", culprit("minecraft", "hotwire", "voxy"))
    }

    @Test
    fun `vanilla is the culprit when only bystanders are on the stack`() {
        Assertions.assertEquals("minecraft", culprit("minecraft", "crashpatch", "notenoughcrashes"))
    }

    @Test
    fun `Hotwire is only the culprit when its own code threw`() {
        Assertions.assertEquals("minecraft", culprit("minecraft", "hotwire-game", "hotwire-core", "crashpatch"))
        Assertions.assertEquals("hotwire-core", culprit("hotwire-core", "minecraft", "sodium"))
    }

    @Test
    fun `the mod a mixin error names comes before the stack`() {
        val thrown = thrownFrom(nec, cause = RuntimeException("Critical injection failure in voxy.mixins.json from mod voxy"))
        Assertions.assertEquals("voxy", ModIdentifier.identifyFromStacktrace(CrashReport("Test", thrown), thrown)?.id)
    }

    @Test
    fun `an older logged error does not replace CrashPatch as the culprit`() {
        val errors = LogScanner.suppressedErrors as MutableList<LogScanner.SuppressedError>
        val older = LogScanner.SuppressedError(ModMetadata("voxy", "Voxy"), emptyList())
        errors.add(0, older)
        try {
            Assertions.assertEquals("Voxy", LogScanner.refineSuspect("Minecraft"))
            Assertions.assertEquals(CrashPatchConstants.NAME, LogScanner.refineSuspect(CrashPatchConstants.NAME))
        } finally {
            errors.remove(older)
        }
    }

    private fun suspects(thrown: Throwable): List<String> =
        NECModIdentifier.getSuspectedModsOf(CrashReport("Test", thrown)).map { it.id() }

    private fun culprit(vararg ids: String): String? =
        ModIdentifier.culpritOf(ids.map { ModMetadata(it, it) })?.id

    private fun frame(owner: Class<*>, method: String) = StackTraceElement(owner.name, method, null, 1)

    private fun thrownFrom(vararg frames: StackTraceElement, cause: Throwable? = null): Thrown =
        Thrown(cause).apply { setStackTrace(frames) }

    private class Thrown(override var cause: Throwable?) : RuntimeException()
}
//?}
