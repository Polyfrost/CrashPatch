package org.polyfrost.crashpatch.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.crashpatch.client.crashes.HotwireDetails

class HotwireDetailsTest {
    private val report = """
        -- System Details --
        Details:
        	Minecraft Version: 26.3
        	Hotwire: Session: turned off AppleSkin
        	Hotwire: This crash: Hotwire involved? YES. This one is Hotwire's: send the newest report
        	!!! If you are reading this, Hotwire caused this crash: Hotwire involved? YES. This one is Hotwire's
        	Fabric Mods: hotwire, crashpatch
    """.trimIndent()

    @Test
    fun `reads Hotwire's lines from the system details`() {
        val lines = HotwireDetails.lines(report)
        Assertions.assertEquals(3, lines.size)
        Assertions.assertEquals("Hotwire: Session: turned off AppleSkin", lines.first())
        Assertions.assertTrue(HotwireDetails.isHotwires(lines))
    }

    @Test
    fun `reports without Hotwire have no lines`() {
        Assertions.assertTrue(HotwireDetails.lines("-- System Details --\nDetails:\n\tMinecraft Version: 26.3").isEmpty())
        Assertions.assertFalse(HotwireDetails.isHotwires(listOf("Hotwire: This crash: Hotwire involved? NO.")))
    }
}
