package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import net.minecraft.client.Minecraft;
import org.polyfrost.crashpatch.client.gui.CrashUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

@Mixin(Minecraft.class)
public abstract class Mixin_CrashInitGui {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void crashpatch$crashInitGui(boolean bl, CallbackInfo ci) throws Throwable {
        if (CrashUI.Companion.getCurrentUI() != null && CrashUI.Companion.getCurrentUI().getShouldCrash()) {
            throw Objects.requireNonNull(CrashUI.Companion.getCurrentUI().getThrowable());
        }
    }
}
//?}
