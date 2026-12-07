package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import com.mojang.blaze3d.systems.RenderSystem;
import fudge.notenoughcrashes.mixinhandlers.InGameCatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InGameCatcher.class, remap = false)
public class Mixin_InGameCatcherResetMatrices {

    @Inject(method = "resetStates", at = @At("HEAD"))
    private static void crashpatch$clearModelViewStack(CallbackInfo ci) {
        RenderSystem.getModelViewStack().clear();
        //? if 1.21.1 {
        /*RenderSystem.applyModelViewMatrix();
        *///?}
    }
}
//?}
