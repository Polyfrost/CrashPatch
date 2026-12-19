package org.polyfrost.crashpatch.plugin

import com.bawnorton.mixinsquared.MixinSquaredBootstrap
import com.bawnorton.mixinsquared.adjuster.MixinAnnotationAdjusterRegistrar
import com.llamalad7.mixinextras.MixinExtrasBootstrap
import org.polyfrost.crashpatch.client.crashes.LogScanner
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import org.spongepowered.asm.mixin.extensibility.IMixinInfo

import org.objectweb.asm.tree.ClassNode

class MixinPlugin : IMixinConfigPlugin {

    override fun getMixins(): MutableList<String>? = null

    override fun getRefMapperConfig(): String? = null
    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean = true

    override fun onLoad(mixinPackage: String) {
        LogScanner.install()
        MixinExtrasBootstrap.init()
        MixinSquaredBootstrap.init()
        //? if >=26.3
        MixinAnnotationAdjusterRegistrar.register(NecRecoverTickRemover)
    }

    override fun acceptTargets(myTargets: MutableSet<String>, otherTargets: MutableSet<String>) {
    }

    override fun preApply(
        targetClassName: String,
        targetClass: ClassNode,
        mixinClassName: String,
        mixinInfo: IMixinInfo
    ) {
    }

    override fun postApply(
        targetClassName: String,
        targetClass: ClassNode,
        mixinClassName: String,
        mixinInfo: IMixinInfo
    ) {
    }

}
