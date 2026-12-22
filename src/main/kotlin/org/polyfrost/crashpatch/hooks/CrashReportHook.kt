package org.polyfrost.crashpatch.hooks

interface CrashReportHook {
    fun `crashpatch$getSuspectedMod`(): String =
        throw AssertionError("Implemented by Mixin_IdentifySuspiciousMod")

    /**
     * The name of the mod that most likely caused the crash, or `Unknown`.
     */
    val suspectedMod: String
        get() = `crashpatch$getSuspectedMod`()
}
