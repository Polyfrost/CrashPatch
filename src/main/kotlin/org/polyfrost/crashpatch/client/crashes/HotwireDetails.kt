package org.polyfrost.crashpatch.client.crashes

object HotwireDetails {
    private const val PROOF = "!!! If you are reading this, Hotwire caused this crash"
    private val DETAIL = Regex("""(?m)^\t((?:Hotwire: |${Regex.escape(PROOF)}: ).*)$""")

    @JvmStatic
    fun lines(report: String): List<String> = DETAIL.findAll(report).map { it.groupValues[1] }.toList()

    @JvmStatic
    fun isHotwires(lines: List<String>): Boolean = lines.any { it.startsWith(PROOF) }
}
