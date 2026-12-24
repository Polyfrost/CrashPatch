package org.polyfrost.crashpatch.test

//? if > 1.8.9 {
import fudge.notenoughcrashes.NotEnoughCrashes
import net.minecraft.CrashReport
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.crashpatch.identifier.ModIdentifier
import org.polyfrost.crashpatch.identifier.ModMetadata
import fudge.notenoughcrashes.stacktrace.ModIdentifier as NECModIdentifier

class SuspectOrderTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setupEnvironment() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
        }
    }

    @Test
    fun `suspects follow the stack, mixins included`() {
        val report = CrashReport::class.java
        val handler = report.declaredMethods.first { it.name.endsWith("afterPopulateEnvironment") }.name
        val minecraft = StackTraceElement(report.name, "getTitle", null, 1)
        val crashPatchMixin = StackTraceElement(report.name, handler, null, 1)
        val nec = StackTraceElement(NotEnoughCrashes::class.java.name, "getLogger", null, 1)

        Assertions.assertEquals(listOf("minecraft", "crashpatch", "notenoughcrashes"), suspects(minecraft, crashPatchMixin, nec))
        Assertions.assertEquals(listOf("notenoughcrashes", "minecraft", "crashpatch"), suspects(nec, crashPatchMixin, minecraft))
    }

    @Test
    fun `a mod that threw is the culprit`() {
        Assertions.assertEquals("voxy", culprit("voxy", "sodium", "minecraft", "crashpatch"))
    }

    @Test
    fun `the closest mod is the culprit when vanilla threw`() {
        Assertions.assertEquals("voxy", culprit("minecraft", "fabricloader", "voxy", "crashpatch"))
    }

    @Test
    fun `vanilla is the culprit when only bystanders are on the stack`() {
        Assertions.assertEquals("minecraft", culprit("minecraft", "crashpatch", "notenoughcrashes"))
    }

    @Test
    fun `CrashPatch is the culprit when its own code threw`() {
        val ownClass = StackTraceElement("org.polyfrost.crashpatch.client.CrashPatchClient", "init", null, 1)
        val ownMixin = StackTraceElement("net.minecraft.client.Minecraft", "wrapOperation\$cjf000\$crashpatch\$recoverTick", null, 1)

        Assertions.assertEquals("crashpatch", culprit("crashpatch", "minecraft", "sodium", top = ownClass))
        Assertions.assertEquals("crashpatch", culprit("minecraft", "crashpatch", "sodium", top = ownMixin))
    }

    private fun suspects(vararg frames: StackTraceElement): List<String> {
        val thrown = RuntimeException().apply { setStackTrace(frames) }
        return NECModIdentifier.getSuspectedModsOf(CrashReport("Test", thrown)).map { it.id() }
    }

    private fun culprit(vararg ids: String, top: StackTraceElement = StackTraceElement("Example", "run", null, 1)): String? {
        val thrown = RuntimeException().apply { setStackTrace(arrayOf(top)) }
        return ModIdentifier.culpritOf(ids.map { ModMetadata(it, it) }, thrown)?.id
    }
}
//?}
