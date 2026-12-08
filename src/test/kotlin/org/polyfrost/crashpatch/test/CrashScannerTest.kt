package org.polyfrost.crashpatch.test

import net.fabricmc.loader.api.FabricLoader
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.crashpatch.client.crashes.CrashScanner

class CrashScannerTest {

    @Test
    fun `solutions have their path placeholders replaced`() {
        val root = FabricLoader.getInstance().gameDir.toAbsolutePath()
        val scan = CrashScanner.scan(
            "",
            extra = mapOf("Solutions" to listOf("Delete %pathindicator%%gameroot%/mods%pathindicator% and %profileroot%/config")),
        )

        Assertions.assertEquals(
            listOf("Delete $root/mods and $root/config"),
            scan?.solutions?.first { !it.isCrashReport }?.solutions,
        )
    }
}
