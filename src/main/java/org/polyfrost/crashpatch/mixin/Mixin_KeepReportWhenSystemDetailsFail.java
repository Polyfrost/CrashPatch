package org.polyfrost.crashpatch.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.resources.language.LanguageManager;
import org.apache.logging.log4j.LogManager;
import org.jspecify.annotations.Nullable;
import org.polyfrost.crashpatch.CrashPatchConstants;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Minecraft.class)
public class Mixin_KeepReportWhenSystemDetailsFail {
    // Startup and shutdown crashes are reported through this outside any catch, so a failed mixin into a class like RenderSystem would stop the report being written
    @WrapMethod(method = "fillReport(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/resources/language/LanguageManager;Ljava/lang/String;Lnet/minecraft/client/Options;Lnet/minecraft/CrashReport;)V")
    private static void crashpatch$keepReportWithoutSystemDetails(@Nullable Minecraft minecraft, @Nullable LanguageManager languageManager, String launchedVersion, @Nullable Options options, CrashReport report, Operation<Void> original) {
        try {
            original.call(minecraft, languageManager, launchedVersion, options, report);
        } catch (Throwable failure) {
            LogManager.getLogger(CrashPatchConstants.NAME).error("Failed to collect system details for the crash report", failure);
            report.addCategory("System details").setDetailError("Error", failure);
        }
    }
}
//?}
