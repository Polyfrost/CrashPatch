package org.polyfrost.crashpatch.test

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.polyfrost.crashpatch.identifier.SuspectFrames

class SuspectFramesTest {

    private val recoverTick = "wrapOperation\$cjf000\$crashpatch\$recoverTick"

    @Test
    fun `a handler that only called its operation is the last suspect`() {
        val thrown = thrownFrom(
            "reset",
            "runTick",
            "mixinextras\$bridge\$runTick\$663",
            "mixinextras\$bridge\$wrapOperation\$fgf000\$catchFrameThrow\$695",
            recoverTick,
            "run",
        )

        Assertions.assertEquals(
            listOf(
                "reset",
                "runTick",
                "mixinextras\$bridge\$runTick\$663",
                "run",
                "mixinextras\$bridge\$wrapOperation\$fgf000\$catchFrameThrow\$695",
                recoverTick,
            ),
            suspects(thrown),
        )
    }

    @Test
    fun `a handler that threw is the first suspect`() {
        Assertions.assertEquals(listOf(recoverTick, "run"), suspects(thrownFrom(recoverTick, "run")))
    }

    @Test
    fun `a handler waiting in the root cause comes after the exceptions wrapping it`() {
        val cause = thrownFrom("reset", "mixinextras\$bridge\$runTick\$663", recoverTick)

        Assertions.assertEquals(
            listOf("reset", "mixinextras\$bridge\$runTick\$663", "join", recoverTick),
            suspects(thrownFrom("join", cause = cause)),
        )
    }

    @Test
    fun `a handler that called something else keeps its place`() {
        Assertions.assertEquals(
            listOf("handleClientCrash", recoverTick, "run"),
            suspects(thrownFrom("handleClientCrash", recoverTick, "run")),
        )
    }

    @Test
    fun `the root cause comes first and suppressed exceptions last`() {
        val thrown = thrownFrom("join", cause = thrownFrom("worker"))
        thrown.addSuppressed(thrownFrom("cleanup"))

        Assertions.assertEquals(listOf("worker", "join", "cleanup"), suspects(thrown))
    }

    @Test
    fun `a cause cycle ends`() {
        val inner = thrownFrom("inner")
        val outer = thrownFrom("outer", cause = inner)
        inner.cause = outer

        Assertions.assertEquals(listOf("inner", "outer"), suspects(outer))
    }

    private fun suspects(thrown: Throwable) = SuspectFrames.of(thrown).map { it.methodName }

    private fun thrownFrom(vararg methods: String, cause: Throwable? = null): Thrown =
        Thrown(cause).apply {
            setStackTrace(methods.map { StackTraceElement("Example", it, "Example.java", 1) }.toTypedArray())
        }

    private class Thrown(override var cause: Throwable?) : RuntimeException()
}
