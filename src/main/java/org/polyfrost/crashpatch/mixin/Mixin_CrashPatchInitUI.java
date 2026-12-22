package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fudge.notenoughcrashes.gui.InitErrorScreen;
import fudge.notenoughcrashes.mixinhandlers.EntryPointCatcher;
import net.minecraft.client.Minecraft;
//? if >= 26.2
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.polyfrost.crashpatch.client.gui.CrashUI;
import org.polyfrost.oneconfig.api.ui.v1.platform.OneConfigComposeScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if < 26.2 {
/*@Mixin(value = Minecraft.class, priority = 1500)
*///? } else {
@Mixin(value = Gui.class, priority = 1500)
//? }
public class Mixin_CrashPatchInitUI {
    // Minecraft resets the screen to the title screen after an init crash so we block that and keep the CrashUI
    // NEC guards the same reset (except on 26.2) so its handler is disabled below
    //? if < 26.2 || >= 26.3 {
    @TargetHandler(
            //? if < 26.2 {
            /*mixin = "fudge.notenoughcrashes.mixins.client.MixinMinecraftClient",
            *///? } else {
            mixin = "fudge.notenoughcrashes.mixins.client.MixinGui",
            //? }
            name = "setScreenDontResetCrashScreen",
            prefix = "handler"
    )
    @ModifyExpressionValue(
            method = "@MixinSquared:Handler",
            at = @At(
                    value = "INVOKE",
                    target = "Lfudge/notenoughcrashes/mixinhandlers/EntryPointCatcher;crashedDuringStartup()Z"
            )
    )
    private boolean crashpatch$setScreenDontResetCrashScreen(boolean original) {
        return false;
    }
    //? }

    // identity check: only the CrashUI instance currently shown may replace the init crash screen
    // NEC's own screen is the fallback for when the CrashUI couldn't be used
    @SuppressWarnings("ReferenceEquality")
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void crashpatch$setScreenDontResetCrashScreen(@Nullable Screen screen, CallbackInfo ci) {
        if (EntryPointCatcher.crashedDuringStartup() && !(screen instanceof InitErrorScreen) && !(screen instanceof OneConfigComposeScreen && screen == CrashUI.Companion.getCurrentInstance())) {
            ci.cancel();
        }
    }
}
//?}
