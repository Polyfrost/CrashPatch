package org.polyfrost.crashpatch.client

//? if > 1.8.9 {
import dev.moon.hotwire.api.HotwireApi

internal object HotwireListener {
    fun register() {
        val api = HotwireApi.getInstance()
        api.addListener { result ->
            if (result.isDone && result.message().contains(" threw at ")) {
                // Fabric Loader forgets mods Hotwire turned off, but Hotwire still knows their names
                val names = result.switched().map { id -> api.findMod(id).map { it.name() }.orElse(id) }
                HotwireCompat.onCrashOff(result.message(), names)
            }
        }
    }
}
//?}
