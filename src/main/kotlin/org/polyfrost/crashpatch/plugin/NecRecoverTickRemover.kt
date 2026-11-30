package org.polyfrost.crashpatch.plugin

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode
import com.bawnorton.mixinsquared.api.MixinAnnotationAdjuster
import org.objectweb.asm.tree.MethodNode

object NecRecoverTickRemover : MixinAnnotationAdjuster {
    private const val NEC_MIXIN = "fudge.notenoughcrashes.mixins.client.MixinMinecraftClient"

    override fun adjust(
        targetClassNames: List<String>,
        mixinClassName: String,
        handlerNode: MethodNode,
        annotationNode: AdjustableAnnotationNode,
    ): AdjustableAnnotationNode? =
        annotationNode.takeUnless { mixinClassName.replace('/', '.') == NEC_MIXIN && handlerNode.name == "recoverTick" }
}
