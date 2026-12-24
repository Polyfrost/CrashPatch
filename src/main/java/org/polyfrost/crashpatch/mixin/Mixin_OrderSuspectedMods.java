package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fudge.notenoughcrashes.platform.CommonModMetadata;
import fudge.notenoughcrashes.stacktrace.ModIdentifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.function.Consumer;

@Mixin(value = ModIdentifier.class, remap = false)
public abstract class Mixin_OrderSuspectedMods {

    @ModifyExpressionValue(method = "identifyFromStacktrace", at = @At(value = "NEW", target = "java/util/HashSet"))
    private static HashSet<CommonModMetadata> crashpatch$keepOrder(HashSet<CommonModMetadata> suspects) {
        return new LinkedHashSet<>();
    }

    // Given a whole stack trace, NEC lists every class owner before any mixin owner, however deep the mixin was
    @ModifyArg(
        method = "identifyFromStacktrace",
        at = @At(
            value = "INVOKE",
            target = "Lfudge/notenoughcrashes/stacktrace/ModIdentifier;visitChildrenThrowables(Ljava/lang/Throwable;Ljava/util/function/Consumer;)V"
        )
    )
    private static Consumer<Throwable> crashpatch$identifyFrameByFrame(Consumer<Throwable> identify) {
        return thrown -> {
            for (StackTraceElement frame : new LinkedHashSet<>(Arrays.asList(thrown.getStackTrace()))) {
                Throwable single = new Throwable();
                single.setStackTrace(new StackTraceElement[]{frame});
                identify.accept(single);
            }
        };
    }
}
//?}
