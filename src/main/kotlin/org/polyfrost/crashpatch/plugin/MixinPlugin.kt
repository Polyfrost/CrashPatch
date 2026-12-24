package org.polyfrost.crashpatch.plugin

import com.bawnorton.mixinsquared.MixinSquaredBootstrap
import com.bawnorton.mixinsquared.adjuster.MixinAnnotationAdjusterRegistrar
import com.llamalad7.mixinextras.MixinExtrasBootstrap
import org.polyfrost.crashpatch.client.crashes.LogScanner
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import org.spongepowered.asm.mixin.extensibility.IMixinInfo

import org.objectweb.asm.tree.ClassNode

class MixinPlugin : IMixinConfigPlugin {

    override fun getMixins(): MutableList<String> {
        val result = mutableListOf<String>()

        //? if > 1.8.9 {
        result.add("Mixin_EntryPointErrorForceCrashPatchUI")
        result.add("Mixin_InGameCatcherForceCrashPatchUI")
        result.add("Mixin_InGameCatcherKeepWorld")
        result.add("Mixin_InGameCatcherResetMatrices")
        result.add("Mixin_KeepReportWhenSystemDetailsFail")
        result.add("Mixin_LogCrashWhenScreenSkipped")
        result.add("Mixin_OrderSuspectedMods")
        //? if <26.1 {
        /*result.add("Mixin_RelayWorkerThreadCrash")
        *///? }
        //? if >=26.3
        result.add("Mixin_CatchFrameOutsideHotwire")
        result.add("Mixin_CrashPatchInitUI")
        result.add("Mixin_CrashInitGui")
        result.add("Mixin_ModLoaders_Debug")
        //?} else {
        /*result.add("Mixin_CatchCrashes")
        result.add("Mixin_AccessBufferBuilder")
        *///?}

        return result
    }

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