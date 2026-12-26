package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class Mixin_KnowDisconnectReason {
    // only written: setting the shadowed field is how this changes Minecraft's own state
    @SuppressWarnings("UnusedVariable")
    @Shadow
    private @Nullable DisconnectionDetails disconnectionDetails;

    // Minecraft sets the reason after closing the channel, and a tick in between shows a disconnect screen without it
    @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At(value = "INVOKE", target = "Lio/netty/channel/Channel;close()Lio/netty/channel/ChannelFuture;", remap = false))
    private void crashpatch$setReasonBeforeClosing(DisconnectionDetails details, CallbackInfo ci) {
        this.disconnectionDetails = details;
    }
}
//?}
