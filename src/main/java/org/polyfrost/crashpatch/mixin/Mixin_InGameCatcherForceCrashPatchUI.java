package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import fudge.notenoughcrashes.mixinhandlers.InGameCatcher;
import net.minecraft.CrashReport;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.polyfrost.crashpatch.CrashPatchConstants;
import org.polyfrost.crashpatch.client.gui.CrashUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = InGameCatcher.class)
public class Mixin_InGameCatcherForceCrashPatchUI {
    @Unique
    private static @Nullable CrashReport crashpatch$crashReport;

    // NEC 4.5.0 moved the body into a private overload that also takes the crashing world
    //~ if >= 26.3 '"displayCrashScreen"' -> '"displayCrashScreen(Lnet/minecraft/CrashReport;IZLjava/nio/file/Path;)V"'
    @ModifyArg(method = "displayCrashScreen(Lnet/minecraft/CrashReport;IZLjava/nio/file/Path;)V", at = @At(value = "INVOKE", target = "Lfudge/notenoughcrashes/stacktrace/CrashUtils;outputReport(Lnet/minecraft/CrashReport;Z)V"), index = 0, remap = false)
    private static CrashReport crashpatch$captureCrashReport(CrashReport report) {
        crashpatch$crashReport = report;
        return report;
    }

    //? if < 26.2 {
    /*@ModifyArg(method = "displayCrashScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", remap = true), index = 0, remap = false)
    *///? } else {
    //~ if >= 26.3 '"displayCrashScreen"' -> '"displayCrashScreen(Lnet/minecraft/CrashReport;IZLjava/nio/file/Path;)V"'
    @ModifyArg(method = "displayCrashScreen(Lnet/minecraft/CrashReport;IZLjava/nio/file/Path;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreenAndShow(Lnet/minecraft/client/gui/screens/Screen;)V", remap = true), index = 0, remap = false)
    //? }
    private static Screen crashpatch$useCrashPatchGui(Screen par1) {
        CrashPatchConstants.recoveredFromCrash = true;
        if (crashpatch$crashReport == null) return par1;
        return new CrashUI(crashpatch$crashReport, CrashUI.GuiType.NORMAL).create();
    }
}
//?}
