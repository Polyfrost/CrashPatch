package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 && < 26.1 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fudge.notenoughcrashes.NotEnoughCrashes;
import fudge.notenoughcrashes.stacktrace.CrashUtils;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
//? if >=1.21.11 {
import net.minecraft.util.Util;
//? } else {
/^import net.minecraft.Util;
^///? }
import org.apache.logging.log4j.LogManager;
import org.polyfrost.crashpatch.CrashPatchConstants;
import org.spongepowered.asm.mixin.Mixin;

import java.util.concurrent.CompletionException;

@Mixin(Util.class)
public class Mixin_RelayWorkerThreadCrash {
    @WrapMethod(method = "onThreadException")
    private static void crashpatch$relayWorkerCrash(Thread thread, Throwable thrown, Operation<Void> original) {
        Throwable cause = thrown instanceof CompletionException ? thrown.getCause() : thrown;
        if (!(cause instanceof ReportedException reported)) {
            original.call(thread, thrown);
            return;
        }

        CrashReport report = reported.getReport();
        report.addCategory("ThreadInfo").setDetail("Name", thread.getName());
        LogManager.getLogger(CrashPatchConstants.NAME).error("Caught exception in thread {}", thread, cause);

        Minecraft client = Minecraft.getInstance();
        if (NotEnoughCrashes.enableGameloopCatching() && client != null && client.isRunning()) {
            client.delayCrash(report);
            return;
        }

        CrashUtils.outputReport(report, true);
        original.call(thread, thrown);
    }
}
*///?}
