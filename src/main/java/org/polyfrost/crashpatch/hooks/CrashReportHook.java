package org.polyfrost.crashpatch.hooks;

public interface CrashReportHook {
    default String crashpatch$getSuspectedMod() {
        throw new AssertionError("Implemented by Mixin_IdentifySuspiciousMod");
    }

    default String getSuspectedMod() {
        return crashpatch$getSuspectedMod();
    }
}
