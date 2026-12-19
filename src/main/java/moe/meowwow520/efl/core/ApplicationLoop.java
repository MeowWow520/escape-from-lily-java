package moe.meowwow520.efl.core;

import moe.meowwow520.efl.graphics.Renderer;
import moe.meowwow520.efl.window.Window;

import java.util.Objects;
import java.util.function.IntSupplier;

/** 所有窗口共享事件泵；关闭最后一个窗口后退出。 */
public class ApplicationLoop {
    private static final long FRAME_INTERVAL_NANOS = 1_000_000_000L / 60;
    private static final double IDLE_WAIT_SECONDS = 0.1;

    private final ApplicationContext context;
    // 当前 Renderer 只调用即时 OpenGL 命令，不持有窗口专属 GPU 资源。
    private final Renderer renderer;
    private final IntSupplier update;
    private boolean running;

    public ApplicationLoop(ApplicationContext context, Renderer renderer, IntSupplier update) {
        this.context = Objects.requireNonNull(context);
        this.renderer = Objects.requireNonNull(renderer);
        this.update = Objects.requireNonNull(update);
    }

    public int run() {
        var runtime = context.getGlfwRuntime();
        if (!runtime.isInitialized() || Thread.currentThread() != runtime.getOwnerThread()) {
            throw new IllegalStateException("Application loop requires the initialized GLFW owner thread");
        }
        if (running) throw new IllegalStateException("Application loop is already running");
        running = true;
        try {
            while (!shouldStop()) {
                long frameStart = System.nanoTime();
                runtime.pollEvents();
                closeRequestedWindows();
                if (shouldStop()) break;

                if (context.getWindows().stream().noneMatch(this::isDrawable)) {
                    runtime.waitEventsTimeout(IDLE_WAIT_SECONDS);
                    continue;
                }

                int result = update.getAsInt();
                if (result != 0) return result;
                closeRequestedWindows();
                if (shouldStop()) break;

                for (Window window : context.getWindows()) {
                    if (!isDrawable(window)) continue;
                    window.makeContextCurrent();
                    var size = window.getState().getFramebufferSize();
                    renderer.render(size.x, size.y);
                    window.swapBuffers();
                }
                waitForNextFrame(frameStart);
            }
            return 0;
        } finally {
            running = false;
        }
    }

    private void closeRequestedWindows() {
        for (Window window : context.getWindows()) {
            if (window.getHandle() == 0 || window.shouldClose()) {
                window.close();
                context.unregisterWindow(window.getUuid());
            }
        }
    }

    private boolean shouldStop() {
        return Thread.currentThread().isInterrupted() || context.getWindows().isEmpty();
    }

    private boolean isDrawable(Window window) {
        var state = window.getState();
        var size = state.getFramebufferSize();
        return window.getHandle() != 0 && !state.isMinimized()
                && size != null && size.x > 0 && size.y > 0;
    }

    private void waitForNextFrame(long frameStart) {
        while (!shouldStop()) {
            long remaining = FRAME_INTERVAL_NANOS - (System.nanoTime() - frameStart);
            if (remaining <= 0) return;
            context.getGlfwRuntime().waitEventsTimeout(remaining / 1_000_000_000.0);
            closeRequestedWindows();
        }
    }
}
