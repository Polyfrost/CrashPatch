package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import fudge.notenoughcrashes.platform.CommonModMetadata;
import fudge.notenoughcrashes.platform.ModsByLocation;
import fudge.notenoughcrashes.platform.NecPlatform;
import fudge.notenoughcrashes.stacktrace.ModIdentifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashSet;
import java.util.Set;

@Mixin(value = ModIdentifier.class, remap = false)
public abstract class Mixin_OrderSuspectedMods {

    @Shadow
    private static Set<CommonModMetadata> identifyFromClass(String className, ModsByLocation modMap) {
        throw new AssertionError();
    }

    @Shadow
    private static Set<CommonModMetadata> identifyFromMixin(IMixinInfo mixin) {
        throw new AssertionError();
    }

    @Shadow
    private static IMixinInfo getMixinInfo(StackTraceElement element) {
        throw new AssertionError();
    }

    @Inject(method = "identifyFromStacktrace", at = @At("RETURN"), cancellable = true)
    private static void crashpatch$keepStackOrder(Throwable thrown, CallbackInfoReturnable<Set<CommonModMetadata>> cir) {
        ModsByLocation modMap = NecPlatform.instance().getModsAtLocationsInDisk();
        Set<CommonModMetadata> suspects = new LinkedHashSet<>();
        for (StackTraceElement frame : org.polyfrost.crashpatch.identifier.ModIdentifier.framesOf(thrown)) {
            IMixinInfo mixin = getMixinInfo(frame);
            if (mixin != null) suspects.addAll(identifyFromMixin(mixin));
            suspects.addAll(identifyFromClass(frame.getClassName(), modMap));
        }
        suspects.addAll(cir.getReturnValue());
        cir.setReturnValue(suspects);
    }
}
//?}
