// ------------------------------------------------------------
// moe.meowwow520.efl.core.ApplicationManager
// 由 MeowWow520 在 2026-12-13 22:33 创建
//
// 类 ApplicationManager:
// 描述:
// ------------------------------------------------------------

package moe.meowwow520.efl.core;

import lombok.Getter;
import moe.meowwow520.efl.base.BaseObject;
import moe.meowwow520.efl.base.Capabilities;
import moe.meowwow520.efl.window.GlfwRuntime;
import moe.meowwow520.efl.window.Window;
import moe.meowwow520.efl.window.config.FramebufferConfig;
import moe.meowwow520.efl.window.config.OpenGLContextConfig;
import moe.meowwow520.efl.window.config.WindowConfig;

import java.io.Closeable;
import java.io.IOException;
import java.util.Objects;

@Getter
public class ApplicationManager extends BaseObject
        implements
        Closeable,
        Capabilities.Lifecycle.Initializable,
        Capabilities.Lifecycle.EventHandler,
        Capabilities.Lifecycle.Runnable,
        Capabilities.Lifecycle.Updatable {

    private static final double IDLE_WAIT_SECONDS = 0.1;

    private final GlfwRuntime glfwRuntime;
    private final ApplicationContext applicationContext;
    private Window mainWindow;
    private boolean initialized;
    private boolean app_running;

    public ApplicationManager() {
        this(new GlfwRuntime());
    }

    protected ApplicationManager(GlfwRuntime glfwRuntime) {
        this.glfwRuntime = Objects.requireNonNull(glfwRuntime);
        applicationContext = new ApplicationContext(glfwRuntime);
        attachContext(applicationContext);
    }

    protected Window createMainWindow() {
        return new Window(applicationContext, WindowConfig.defaults(),
                FramebufferConfig.defaults(), OpenGLContextConfig.defaults());
    }

    public void destroy() throws IOException {
        close();
    }

    @Override
    public int initialize() throws IOException {
        if (initialized) {
            LOGGER.warn("Has initialized, initialize() called twice");
            return glfwRuntime.initialize();
        }

        boolean success = false;

        try {
            if (glfwRuntime.initialize() != 0) {
                LOGGER.error("Failed to initialize GLFW");
                return -1;
            }

            mainWindow = createMainWindow();
            if (mainWindow.initialize() != 0) {
                LOGGER.error("Failed to initialize main window");
                return -1;
            }

            applicationContext.registerWindow(mainWindow);

            LOGGER.info("Application initialized");
            initialized = true;
            success = true;
            return 0;
        } finally {
            if (!success) close();
        }
    }

    public void requestExit() {
        requireInitialized();
        for (Window window : applicationContext.getWindows()) {
            if (window.getHandle() != 0) window.requestClose();
        }
    }

    @Override
    public void close() {
        Thread ownerThread = glfwRuntime.getOwnerThread();
        if (ownerThread != null
                && Thread.currentThread() != ownerThread) {
            throw new IllegalStateException(
                    "Application must be closed on the GLFW owner thread"
            );
        }

        try {
            RuntimeException failure = null;
            var windows = new java.util.ArrayList<>(applicationContext.getWindows());
            // 初始化失败时，初始窗口可能还没有注册。
            if (mainWindow != null && !windows.contains(mainWindow)) windows.add(mainWindow);
            for (Window window : windows) {
                try {
                    window.close();
                } catch (RuntimeException e) {
                    if (failure == null) failure = e;
                    else failure.addSuppressed(e);
                } finally {
                    applicationContext.unregisterWindow(window.getUuid());
                }
            }
            if (failure != null) throw failure;
        } finally {
            mainWindow = null;
            initialized = false;
            glfwRuntime.close();
        }
    }

    private void requireInitialized() {
        if (!initialized
                || !glfwRuntime.isInitialized()) {
            throw new IllegalStateException(
                    "Application has not been initialized"
            );
        }

        if (Thread.currentThread() != glfwRuntime.getOwnerThread()) {
            throw new IllegalStateException(
                    "Application operations must run on the GLFW owner thread"
            );
        }
    }

    @Override
    public void run() {
        requireInitialized();
        if (app_running) throw new IllegalStateException("Application is already running");

        applicationContext.getFrameClock().reset();
        app_running = true;
        try {
            while (beginFrame()) {
                try {
                    if (handleEvents() != 0) break;
                    if (update() != 0) break;
                    render();
                } finally {
                    endFrame();
                }
            }
        } finally {
            app_running = false;
        }
    }

    // GLFW 收集事件时还没有开始计时。所有窗口都不可绘制时暂停逻辑。
    private boolean beginFrame() {
        var clock = applicationContext.getFrameClock();
        if (clock.isStarted()) waitForNextFrame();

        while (!shouldStop()) {
            glfwRuntime.pollEvents();
            closeRequestedWindows();
            if (shouldStop()) return false;

            if (applicationContext.getWindows().stream().anyMatch(this::isDrawable)) {
                clock.beginFrame();
                return true;
            }

            clock.reset();
            glfwRuntime.waitEventsTimeout(IDLE_WAIT_SECONDS);
        }
        return false;
    }

    @Override
    public int handleEvents() {
        for (Window window : applicationContext.getWindows()) {
            if (isClosing(window)) continue;
            int result = window.handleEvents();
            if (result != 0) return result;
        }
        return 0;
    }

    @Override
    public int update() {
        for (Window window : applicationContext.getWindows()) {
            if (isClosing(window)) continue;
            int result = window.update();
            if (result != 0) return result;
        }
        return 0;
    }

    private void render() {
        for (Window window : applicationContext.getWindows()) {
            if (Thread.currentThread().isInterrupted()) return;
            if (!isClosing(window) && isDrawable(window)) window.render();
        }
    }

    private void endFrame() {
        applicationContext.getFrameClock().endFrame();
        closeRequestedWindows();
    }

    private void waitForNextFrame() {
        var clock = applicationContext.getFrameClock();
        while (!shouldStop()) {
            long remaining = clock.getRemainingNanos();
            if (remaining <= 0) return;
            // GLFW 可能被事件提前唤醒，每次按当前目标帧率重新计算。
            glfwRuntime.waitEventsTimeout(remaining / 1_000_000_000.0);
            closeRequestedWindows();
        }
    }

    private boolean shouldStop() {
        return Thread.currentThread().isInterrupted() || applicationContext.getWindows().isEmpty();
    }

    private boolean isClosing(Window window) {
        return window.getHandle() == 0 || window.shouldClose();
    }

    private boolean isDrawable(Window window) {
        var state = window.getState();
        var size = state.getFramebufferSize();
        return !state.isMinimized() && size != null && size.x > 0 && size.y > 0;
    }

    private void closeRequestedWindows() {
        for (Window window : applicationContext.getWindows()) {
            if (isClosing(window)) {
                window.close();
                applicationContext.unregisterWindow(window.getUuid());
            }
        }
    }
}
