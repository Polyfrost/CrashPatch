package org.polyfrost.crashpatch.mixin;

import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class Mixin_KnowLegacyDisconnectReason {
    // only written: setting the shadowed field is how this changes Minecraft's own state
    @SuppressWarnings("UnusedVariable")
    @Shadow
    private @Nullable Component disconnectReason;

    // Minecraft sets the reason after closing the channel, and a tick in between shows a disconnect screen without it
    @Inject(method = "disconnect", at = @At(value = "INVOKE", target = "Lio/netty/channel/Channel;close()Lio/netty/channel/ChannelFuture;", remap = false))
    private void crashpatch$setReasonBeforeClosing(Component reason, CallbackInfo ci) {
        this.disconnectReason = reason;
    }
}
