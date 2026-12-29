package org.polyfrost.crashpatch.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.render.ProgressRenderError;
import net.minecraft.client.gui.Font;
import net.minecraft.client.render.Window;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.renderer.texture.TextureManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.resource.manager.ReloadableResourceManager;
import net.minecraft.client.resource.manager.SimpleReloadableResourceManager;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.text.LiteralText;
import net.minecraft.util.crash.CrashException;
import net.minecraft.CrashReport;
import net.minecraft.Util;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.polyfrost.compose.minecraft.render.gl.GlHost;
import org.polyfrost.crashpatch.CrashPatchConstants;
import org.polyfrost.crashpatch.client.CrashPatchConfig;
import org.polyfrost.crashpatch.client.gui.CrashUI;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.FutureTask;

/**
 * Runs the game loop itself so that crashes show CrashPatch's screen and the game keeps going.
 *
 * @author Runemoro
 */
@Mixin(value = Minecraft.class, priority = -9000)
public abstract class Mixin_CatchCrashes {
    @Shadow @Final private static Logger LOGGER;
    @Shadow public static byte @Nullable [] MEMORY_RESERVED_FOR_CRASH;
    @Shadow volatile boolean running;
    @Shadow private boolean crashed;
    @Shadow private @Nullable CrashReport crashReport;
    // only written: setting the shadowed field is how this changes Minecraft's own state
    @SuppressWarnings("UnusedVariable")
    @Shadow private long f3CTime;
    @Shadow public Options options;
    @Shadow private ReloadableResourceManager resourceManager;
    @Shadow @Final private ResourceMetadataSerializers resourceMetadataSerializers;
    @Shadow private TextureManager textureManager;
    @Shadow private LanguageManager languageManager;
    @Shadow public Font font;
    @Shadow private @Nullable RenderTarget renderTarget;
    @Shadow public @Nullable Screen screen;
    @Shadow public int width;
    @Shadow public int height;
    // only written: setting the shadowed field is how this changes Minecraft's own state
    @SuppressWarnings("UnusedVariable")
    @Shadow private int missTime;
    @Shadow public GameRenderer gameRenderer;
    @Shadow @Final private Queue<FutureTask<?>> tasks;

    @Shadow protected abstract void init();
    @Shadow protected abstract void runGame();
    @Shadow public abstract void shutdown();
    @Shadow public abstract void setScreen(@Nullable Screen screen);
    @Shadow public abstract CrashReport populateCrashReport(CrashReport report);
    @Shadow public abstract void gameCrashed(CrashReport report);
    @Shadow public abstract void reloadResources();
    @Shadow public abstract void updateDisplay();
    @Shadow protected abstract void logGlError(String message);
    @Shadow public abstract @Nullable ClientPacketListener getConnection();
    @Shadow public abstract void setWorld(@Nullable ClientLevel world);

    @Unique private boolean crashpatch$letDie = false;
    @Unique private int crashpatch$clientCrashCount = 0;
    @Unique private int crashpatch$serverCrashCount = 0;

    @AllowInjector.CancellableInject(reason = "Replaces the game loop to recover from crashes; order = MAX keeps other HEAD injections first")
    @Inject(method = "run", at = @At("HEAD"), cancellable = true, order = Integer.MAX_VALUE)
    private void crashpatch$run(CallbackInfo ci) {
        ci.cancel();
        running = true;
        try {
            init();
        } catch (Throwable throwable) {
            CrashReport report = CrashReport.of(throwable, "Initializing game");
            report.addCategory("Initialization");
            crashpatch$displayInitErrorScreen(populateCrashReport(report));
            return;
        }
        try {
            while (running) {
                if (!crashed || crashReport == null) {
                    try {
                        runGame();
                    } catch (CrashException e) {
                        crashpatch$clientCrashCount++;
                        populateCrashReport(e.getReport());
                        crashpatch$addInfoToCrash(e.getReport());
                        crashpatch$resetGameState(false);
                        LOGGER.fatal("Reported exception thrown!", e);
                        crashpatch$displayCrashScreen(e.getReport());
                    } catch (ProgressRenderError e) {
                        throw e;
                    } catch (OutOfMemoryError e) {
                        crashpatch$clientCrashCount++;
                        crashpatch$resetGameState(true);
                        CrashReport report = populateCrashReport(new CrashReport("Out of memory", e));
                        crashpatch$addInfoToCrash(report);
                        LOGGER.fatal("Out of memory!", e);
                        crashpatch$displayCrashScreen(report);
                    } catch (Throwable e) {
                        crashpatch$clientCrashCount++;
                        CrashReport report = populateCrashReport(new CrashReport("Unexpected error", e));
                        crashpatch$addInfoToCrash(report);
                        crashpatch$resetGameState(false);
                        LOGGER.fatal("Unreported exception thrown!", e);
                        crashpatch$displayCrashScreen(report);
                    }
                } else {
                    crashpatch$serverCrashCount++;
                    crashpatch$addInfoToCrash(crashReport);
                    crashpatch$resetGameState(true);
                    crashpatch$displayCrashScreen(crashReport);
                    crashed = false;
                    crashReport = null;
                }
            }
        } catch (ProgressRenderError ignored) {
            // thrown to stop the game, which vanilla's loop ignores too
        } finally {
            shutdown();
        }
    }

    @WrapWithCondition(method = "gameCrashed", at = @At(value = "INVOKE", target = "Ljava/lang/System;exit(I)V"))
    private boolean crashpatch$exitIfDying(int status) {
        return crashpatch$letDie;
    }

    @Unique
    private void crashpatch$displayCrashScreen(CrashReport report) {
        try {
            if (!CrashPatchConfig.INSTANCE.getInGameCrashPatch()) {
                crashpatch$letDie = true;
            } else if (crashpatch$clientCrashCount >= CrashPatchConfig.INSTANCE.getCrashLimit() || crashpatch$serverCrashCount >= CrashPatchConfig.INSTANCE.getCrashLimit()) {
                LOGGER.error("Crash limit reached, exiting game");
                crashpatch$letDie = true;
            }
            gameCrashed(report);
            CrashPatchConstants.recoveredFromCrash = true;

            f3CTime = -1;
            options.debugEnabled = false;

            setScreen(new CrashUI(report).create());
        } catch (Throwable t) {
            LOGGER.error("An uncaught exception occurred while displaying the crash screen, making normal report instead", t);
            crashpatch$letDie = true;
            gameCrashed(report);
        }
    }

    @Unique
    private void crashpatch$addInfoToCrash(CrashReport report) {
        report.getSystemDetails().add("Client Crashes Since Restart", () -> String.valueOf(crashpatch$clientCrashCount));
        report.getSystemDetails().add("Integrated Server Crashes Since Restart", () -> String.valueOf(crashpatch$serverCrashCount));
    }

    @Unique
    private void crashpatch$resetGameState(boolean freeingMemory) {
        try {
            int originalMemoryReserveSize = -1;
            try {
                if (MEMORY_RESERVED_FOR_CRASH != null) {
                    originalMemoryReserveSize = MEMORY_RESERVED_FOR_CRASH.length;
                    MEMORY_RESERVED_FOR_CRASH = new byte[0];
                }
            } catch (Throwable ignored) {
                // freeing the reserve is best effort
            }

            BufferBuilder buffer = Tesselator.getInstance().getBuffer();
            if (buffer.building) {
                buffer.end();
            }
            if (renderTarget != null) {
                renderTarget.unbindWrite();
            }
            GlStateManager.matrixMode(5888);

            boolean leaveWorld = crashpatch$clientCrashCount >= CrashPatchConfig.INSTANCE.getLeaveLimit() || crashpatch$serverCrashCount >= CrashPatchConfig.INSTANCE.getLeaveLimit();
            if (leaveWorld && !freeingMemory) {
                LOGGER.error("Crash limit reached, exiting world");
                CrashUI.Companion.setLeaveWorldCrash(true);
            }

            if (leaveWorld || freeingMemory) {
                ClientPacketListener listener = getConnection();
                try {
                    setWorld(null);
                } finally {
                    // disconnecting first can stop the integrated server before it runs the task that setWorld waits for
                    if (listener != null) {
                        listener.getConnection().disconnect(new LiteralText("[CrashPatch] Client crashed"));
                    }
                }

                if (gameRenderer.hasShader()) {
                    gameRenderer.closeShader();
                }

                tasks.clear();
            }

            if (originalMemoryReserveSize != -1) {
                try {
                    MEMORY_RESERVED_FOR_CRASH = new byte[originalMemoryReserveSize];
                } catch (Throwable ignored) {
                    // restoring the reserve is best effort
                }
            }
            System.gc();
        } catch (Throwable t) {
            LOGGER.error("Failed to reset state after a crash", t);
        }
    }

    @Unique
    private void crashpatch$displayInitErrorScreen(CrashReport report) {
        try {
            if (!CrashPatchConfig.INSTANCE.getInitCrashPatch()) {
                crashpatch$letDie = true;
            }
            gameCrashed(report);

            if (renderTarget == null) {
                LOGGER.error("Game failed to initialize before the window was created, skipping the init error screen");
                crashpatch$letDie = true;
                gameCrashed(report);
                return;
            }

            resourceManager = new SimpleReloadableResourceManager(resourceMetadataSerializers);
            textureManager = new TextureManager(resourceManager);
            resourceManager.addListener(textureManager);
            languageManager = new LanguageManager(resourceMetadataSerializers, options.language);
            resourceManager.addListener(languageManager);
            reloadResources();
            font = new Font(options, new ResourceLocation("textures/font/ascii.png"), textureManager, false);
            resourceManager.addListener(font);
            running = true;
            crashpatch$runGuiLoop(new CrashUI(report, CrashUI.GuiType.INIT), renderTarget);
        } catch (Throwable t) {
            if (!crashpatch$letDie) {
                LOGGER.error("An uncaught exception occurred while displaying the init error screen, making normal report instead", t);
            }
        }
        crashpatch$letDie = true;
        gameCrashed(report);
    }

    // identity check: the loop runs until something replaces this exact screen
    @SuppressWarnings("ReferenceEquality")
    @Unique
    private void crashpatch$runGuiLoop(CrashUI crashUI, RenderTarget renderTarget) throws Throwable {
        Screen crashScreen = crashUI.create();
        setScreen(crashScreen);
        Queue<FutureTask<?>> scheduled = tasks;
        while (running && screen == crashScreen) {
            if (Display.isCreated() && Display.isCloseRequested()) {
                System.exit(0);
            }
            synchronized (scheduled) {
                while (!scheduled.isEmpty()) {
                    Util.run(scheduled.poll(), LOGGER);
                }
            }
            missTime = 10000;
            screen.handleInputs();
            screen.tick();

            GlStateManager.pushMatrix();
            GlStateManager.clear(16640);
            renderTarget.bindWrite(true);
            GlStateManager.enableTexture();
            GlStateManager.viewport(0, 0, width, height);

            Window window = new Window((Minecraft) (Object) this);
            GlStateManager.clear(256);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0D, window.getScaledWidth(), window.getScaledHeight(), 0.0D, 1000.0D, 3000.0D);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
            GlStateManager.clear(256);

            int mouseX = Mouse.getX() * window.getWidth() / width;
            int mouseY = window.getHeight() - Mouse.getY() * window.getHeight() / height - 1;
            screen.render(mouseX, mouseY, 0);
            if (crashUI.getShouldCrash()) {
                crashpatch$letDie = true;
                throw Objects.requireNonNull(crashUI.getThrowable());
            }

            renderTarget.unbindWrite();
            GlStateManager.popMatrix();

            GlHost.INSTANCE.drawBeforeBlit();
            GlStateManager.pushMatrix();
            renderTarget.draw(width, height);
            GlStateManager.popMatrix();

            updateDisplay();
            Display.sync(60);
            logGlError("CrashPatch GUI Loop");
        }
    }
}
