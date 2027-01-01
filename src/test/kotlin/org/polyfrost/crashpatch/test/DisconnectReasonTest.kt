package org.polyfrost.crashpatch.test

import io.netty.channel.embedded.EmbeddedChannel
import net.minecraft.network.Connection
//? if > 1.8.9 {
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.PacketFlow
//?} else {
/*import net.minecraft.network.PacketFlow
import net.minecraft.text.LiteralText
*///?}
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class DisconnectReasonTest {
    @Test
    fun `the reason is known as soon as the channel is closed`() {
        val connection = Connection(PacketFlow.CLIENTBOUND)
        val channel = EmbeddedChannel(connection)
        var known: Any? = null
        //~ if = 1.8.9 'disconnectionDetails?.reason()' -> 'disconnectReason'
        channel.closeFuture().addListener { known = connection.disconnectionDetails?.reason() }

        //~ if = 1.8.9 'Component.literal("kicked")' -> 'LiteralText("kicked")'
        val reason = Component.literal("kicked")
        connection.disconnect(reason)

        assertSame(reason, known)
    }
}
