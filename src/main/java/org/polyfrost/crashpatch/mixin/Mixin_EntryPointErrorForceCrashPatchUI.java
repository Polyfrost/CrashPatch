package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import fudge.notenoughcrashes.gui.InitErrorScreen;
import fudge.notenoughcrashes.mixinhandlers.EntryPointCatcher;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.polyfrost.crashpatch.client.gui.CrashUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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

    // NEC's guard blocks the CrashUI when Mixin_CrashPatchInitUI didn't apply, and without a screen the game crashes again
    @Inject(method = "displayInitErrorScreen", at = @At("TAIL"), remap = false)
    private static void crashpatch$fallBackToNecScreen(CallbackInfo ci) {
        if (crashReport == null) return;
        Minecraft client = Minecraft.getInstance();
        //? if < 26.2 {
        /*if (!(client.screen instanceof CrashUI)) client.setScreen(new InitErrorScreen(crashReport));
        *///? } else {
        if (!(client.gui.screen() instanceof CrashUI)) client.setScreenAndShow(new InitErrorScreen(crashReport));
        //? }
    }
}
//?}
