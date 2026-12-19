package org.polyfrost.crashpatch.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screen.menu.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.crashpatch.CrashPatchConstants;
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.URI;
import java.util.List;

// ConnectScreen has no mouseClicked of its own, so the click goes through Screen's
@Mixin(Screen.class)
public class Mixin_OpenSupportLinkWhenConnectionStuck {
    @Shadow public int width;
    @Shadow protected Font font;

    @Inject(method = "mouseClicked", at = @At("TAIL"))
    private void crashpatch$openSupportLink(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (!((Object) this instanceof ConnectScreen) || !CrashPatchConstants.recoveredFromCrash || button != 0) {
            return;
        }
        List<String> list = this.font.split(ChatFormatting.RED + CrashPatchConstants.CONNECTION_STUCK_WARNING, width);
        int width = -1;
        for (String text : list) {
            width = Math.max(width, this.font.width(text));
        }

        int left = (this.width / 2) - width / 2;
        if ((width == -1 || (left < mouseX && left + width > mouseX)) && (mouseY > 5 && mouseY < 15 + ((list.size() - 1) * (this.font.lineHeight + 2)))) {
            DesktopHelper.browse(URI.create("https://discord.gg/polyfrost"));
        }
    }
}
