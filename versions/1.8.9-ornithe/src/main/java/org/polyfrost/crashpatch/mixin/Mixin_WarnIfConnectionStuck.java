package org.polyfrost.crashpatch.mixin;

import net.minecraft.client.gui.screen.menu.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.ChatFormatting;
import org.polyfrost.crashpatch.CrashPatchConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;

@Mixin(ConnectScreen.class)
public class Mixin_WarnIfConnectionStuck extends Screen {
    @Inject(method = "render", at = @At("TAIL"))
    private void crashpatch$drawWarningText(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
        if (CrashPatchConstants.recoveredFromCrash) {
            crashpatch$drawSplitCenteredString(ChatFormatting.RED + CrashPatchConstants.CONNECTION_STUCK_WARNING, width / 2, 5, Color.WHITE.getRGB());
        }
    }

    @Unique
    public void crashpatch$drawSplitCenteredString(String text, int x, int y, int color) {
        for (String line : this.font.split(text, width)) {
            drawCenteredString(this.font, line, x, y, color);
            y += this.font.lineHeight + 2;
        }
    }
}
