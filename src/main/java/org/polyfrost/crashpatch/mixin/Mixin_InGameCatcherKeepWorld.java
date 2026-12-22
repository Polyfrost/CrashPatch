package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fudge.notenoughcrashes.mixinhandlers.InGameCatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
//? if 1.21.1
//import java.util.Queue;

@Mixin(value = InGameCatcher.class, remap = false)
public class Mixin_InGameCatcherKeepWorld {

    @Unique
    private static final long CRASH_WINDOW_MS = 10_000L;

    @Unique
    private static long crashpatch$keptAliveAt = 0L;

    @Unique
    private static @Nullable Boolean crashpatch$latchedDecision = null;

    //? if 1.21.1 {
    /*@WrapMethod(method = "cleanupBeforeMinecraft")
    private static void crashpatch$keepWorldOnCleanup(Queue<Runnable> tasks, Operation<Void> original) {
        if (!crashpatch$latchKeepWorld()) original.call(tasks);
    }
    *///?} else {
    @WrapMethod(method = "cleanupBeforeMinecraft")
    private static void crashpatch$keepWorldOnCleanup(Operation<Void> original) {
        if (!crashpatch$latchKeepWorld()) original.call();
    }
    //?}

    @WrapMethod(method = "resetCriticalGameState")
    private static void crashpatch$keepWorldOnReset(Operation<Void> original) {
        boolean keep;
        if (crashpatch$latchedDecision != null) {
            keep = crashpatch$latchedDecision;
            crashpatch$latchedDecision = null;
        } else {
            keep = crashpatch$decideKeepWorld();
        }
        if (!keep) original.call();
    }

    @Unique
    private static boolean crashpatch$latchKeepWorld() {
        boolean keep = crashpatch$decideKeepWorld();
        crashpatch$latchedDecision = keep;
        return keep;
    }

    @Unique
    private static boolean crashpatch$decideKeepWorld() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.hasSingleplayerServer()) return false;
        if (!crashpatch$canTick(mc)) {
            //? if >= 1.21.6 {
            mc.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            //?} else
            //mc.level.disconnect();
            return false;
        }

        long now = System.currentTimeMillis();
        if (crashpatch$keptAliveAt != 0L && now - crashpatch$keptAliveAt <= CRASH_WINDOW_MS) {
            crashpatch$keptAliveAt = 0L;
            return false;
        }

        crashpatch$keptAliveAt = now;
        return true;
    }

    @Unique
    private static boolean crashpatch$canTick(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null) return false;
        ClientPacketListener connection = mc.getConnection();
        return connection != null && connection.getConnection().isConnected();
    }
}
//?}
