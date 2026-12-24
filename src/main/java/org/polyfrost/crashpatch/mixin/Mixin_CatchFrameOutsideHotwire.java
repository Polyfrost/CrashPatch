package org.polyfrost.crashpatch.mixin;

//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fudge.notenoughcrashes.NotEnoughCrashes;
import fudge.notenoughcrashes.mixinhandlers.InGameCatcher;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Minecraft.class, priority = 2000)
public class Mixin_CatchFrameOutsideHotwire {
    // identity check: addSuppressed throws when a throwable would suppress itself
    @SuppressWarnings("ReferenceEquality")
    @WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;runTick(Z)V"))
    private void crashpatch$recoverTick(Minecraft game, boolean advance, Operation<Void> original) {
        try {
            original.call(game, advance);
        } catch (Throwable thrown) {
            if (thrown instanceof OutOfMemoryError || !NotEnoughCrashes.enableGameloopCatching()) {
                throw thrown;
            }
            CrashReport report = thrown instanceof ReportedException reported
                    ? reported.getReport() : CrashReport.forThrowable(thrown, "Unexpected error");
            try {
                InGameCatcher.handleClientCrash(game.fillReport(report));
            } catch (Throwable failure) {
                NotEnoughCrashes.getLogger().error("Crash recovery failed", failure);
                if (failure != report.getException()) {
                    report.getException().addSuppressed(failure);
                }
                throw new ReportedException(report);
            }
        }
    }
}
//?}
