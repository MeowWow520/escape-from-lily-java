// ------------------------------------------------------------
// moe.meowwow520.efl.core.ApplicationLoop
// Created by MeowWow520 on 2026-12-14 at 00:07
//
// Class ApplicationLoop:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.core;

import moe.meowwow520.efl.graphics.Renderer;
import moe.meowwow520.efl.window.GlfwRuntime;
import moe.meowwow520.efl.window.Window;

import java.util.Objects;
import java.util.function.IntSupplier;

public class ApplicationLoop {
    private static final long FRAME_INTERVAL_NANOS = 1_000_000_000L / 60;
    private static final double IDLE_WAIT_SECONDS = 0.1;

    private final GlfwRuntime glfwRuntime;
    private final Window window;
    private final Renderer renderer;
    private final IntSupplier update;
    private boolean running;

    public ApplicationLoop(
            GlfwRuntime glfwRuntime,
            Window window,
            Renderer renderer,
            IntSupplier update
    ) {
        this.glfwRuntime = Objects.requireNonNull(glfwRuntime);
        this.window = Objects.requireNonNull(window);
        this.renderer = Objects.requireNonNull(renderer);
        this.update = Objects.requireNonNull(update);
    }

    public int run() {
        if (!glfwRuntime.isInitialized()
                || Thread.currentThread() != glfwRuntime.getOwnerThread()) {
            throw new IllegalStateException(
                    "Application loop requires the initialized GLFW owner thread"
            );
        }
        if (running) {
            throw new IllegalStateException("Application loop is already running");
        }

        running = true;
        try {
            while (!shouldStop()) {
                long frameStart = System.nanoTime();
                glfwRuntime.pollEvents();
                if (shouldStop()) {
                    break;
                }

                // 最小化或绘图区域为空时暂停更新和绘制，继续处理事件。
                if (!isDrawable()) {
                    glfwRuntime.waitEventsTimeout(IDLE_WAIT_SECONDS);
                    continue;
                }

                int result = update.getAsInt();
                if (result != 0) {
                    return result;
                }
                if (shouldStop()) {
                    break;
                }
                if (!isDrawable()) {
                    continue;
                }

                var framebufferSize = window.getState().getFramebufferSize();
                renderer.render(framebufferSize.x, framebufferSize.y);
                window.swapBuffers();
                waitForNextFrame(frameStart);
            }
            return 0;
        } finally {
            running = false;
        }
    }

    private boolean shouldStop() {
        return Thread.currentThread().isInterrupted() || window.shouldClose();
    }

    private boolean isDrawable() {
        var state = window.getState();
        var size = state.getFramebufferSize();
        return !state.isMinimized() && size.x > 0 && size.y > 0;
    }

    private void waitForNextFrame(long frameStart) {
        while (!shouldStop()) {
            long remaining = FRAME_INTERVAL_NANOS - (System.nanoTime() - frameStart);
            if (remaining <= 0) {
                return;
            }
            // 事件可能提前唤醒等待，因此每次重新计算剩余时间。
            glfwRuntime.waitEventsTimeout(remaining / 1_000_000_000.0);
        }
    }
}
