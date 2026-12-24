package org.polyfrost.crashpatch.plugin

import com.bawnorton.mixinsquared.MixinSquaredBootstrap
import com.bawnorton.mixinsquared.adjuster.MixinAnnotationAdjusterRegistrar
import com.llamalad7.mixinextras.MixinExtrasBootstrap
import org.polyfrost.crashpatch.client.crashes.LogScanner
import org.polyfrost.mixin.PolyfrostMixinPlugin

class MixinPlugin : PolyfrostMixinPlugin() {

    override fun onLoad(mixinPackage: String) {
        super.onLoad(mixinPackage)
        LogScanner.install()
        MixinExtrasBootstrap.init()
        MixinSquaredBootstrap.init()
        //? if >=26.3
        MixinAnnotationAdjusterRegistrar.register(NecRecoverTickRemover)
    }
}
