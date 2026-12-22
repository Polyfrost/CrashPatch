package org.polyfrost.crashpatch.mixin;

import net.minecraft.client.Minecraft;
//? if >= 26.2
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.polyfrost.crashpatch.client.utils.DisconnectedScreenHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if < 26.2 {
/*@Mixin(Minecraft.class)
*///? } else {
@Mixin(Gui.class)
//? }
public class Mixin_OverrideDisconnectedScreen {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void crashpatch$onGUIDisplay(@Nullable Screen screen, CallbackInfo ci) {
        if (DisconnectedScreenHook.onScreenDisplayed(screen)) {
            ci.cancel();
        }
    }
}
