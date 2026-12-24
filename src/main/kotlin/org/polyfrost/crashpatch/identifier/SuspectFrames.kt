package org.polyfrost.crashpatch.identifier

import java.util.Collections
import java.util.IdentityHashMap

object SuspectFrames {

    private const val OPERATION_BRIDGE = "mixinextras\$bridge\$"

    @JvmStatic
    fun of(thrown: Throwable): List<StackTraceElement> {
        val (forwarders, others) = rootCauseFirst(thrown, Collections.newSetFromMap(IdentityHashMap()))
            .flatMap { it.stackTrace.asList().zipWithCallee() }
            .partition { (_, callee) -> callee?.methodName?.startsWith(OPERATION_BRIDGE) == true }
        return (others + forwarders).map { (frame, _) -> frame }
    }

    private fun rootCauseFirst(thrown: Throwable, seen: MutableSet<Throwable>): List<Throwable> {
        val chain = generateSequence(thrown) { it.cause }.takeWhile { seen.add(it) }.toList()
        return chain.asReversed() + chain.flatMap { it.suppressedExceptions }.flatMap { rootCauseFirst(it, seen) }
    }

    private fun List<StackTraceElement>.zipWithCallee(): List<Pair<StackTraceElement, StackTraceElement?>> =
        mapIndexed { i, frame -> frame to getOrNull(i - 1) }
}
