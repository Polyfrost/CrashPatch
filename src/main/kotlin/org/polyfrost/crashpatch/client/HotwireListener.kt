package org.polyfrost.crashpatch.client

//? if > 1.8.9 {
import dev.moon.hotwire.api.HotwireApi

internal object HotwireListener {
    fun register() {
        HotwireApi.getInstance().addListener { result ->
            if (result.isDone && result.message().contains(" threw at ")) {
                HotwireCompat.onCrashOff(result.message(), result.switched())
            }
        }
    }
}
//?}
