package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import fudge.notenoughcrashes.mixinhandlers.EntryPointCatcher;
import net.minecraft.CrashReport;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.polyfrost.crashpatch.client.gui.CrashUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = EntryPointCatcher.class)
public class Mixin_EntryPointErrorForceCrashPatchUI {
    @Shadow(remap = false)
    private static @Nullable CrashReport crashReport;

    //? if < 26.2 {
    /*@ModifyArg(method = "displayInitErrorScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"), index = 0)
    *///? } else {
    @ModifyArg(method = "displayInitErrorScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreenAndShow(Lnet/minecraft/client/gui/screens/Screen;)V"), index = 0)
    //? }
    private static Screen crashpatch$useCrashPatchGui(Screen screen) {
        if (crashReport == null) return screen;
        return new CrashUI(crashReport, CrashUI.GuiType.INIT).create();
    }
}
//?}
