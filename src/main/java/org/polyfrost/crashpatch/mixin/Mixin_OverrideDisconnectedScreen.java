package org.polyfrost.crashpatch.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
//? if >= 26.2
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.polyfrost.crashpatch.client.utils.DisconnectedScreenHook;
import org.spongepowered.asm.mixin.Mixin;

//? if < 26.2 {
/*@Mixin(Minecraft.class)
*///? } else {
@Mixin(Gui.class)
//? }
public class Mixin_OverrideDisconnectedScreen {
    @WrapMethod(method = "setScreen")
    private void crashpatch$onGUIDisplay(@Nullable Screen screen, Operation<Void> original) {
        if (!DisconnectedScreenHook.onScreenDisplayed(screen)) {
            original.call(screen);
        }
    }
}
