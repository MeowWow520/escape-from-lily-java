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
import moe.meowwow520.efl.graphics.Renderer;
import moe.meowwow520.efl.window.Window;
import moe.meowwow520.efl.window.config.FramebufferConfig;
import moe.meowwow520.efl.window.config.OpenGLContextConfig;
import moe.meowwow520.efl.window.config.WindowConfig;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFWErrorCallback;

import java.io.Closeable;
import java.io.IOException;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

@Getter
public class ApplicationManager extends BaseObject
        implements
        Closeable,
        Capabilities.Lifecycle.Initializable,
        Capabilities.Lifecycle.Runnable,
        Capabilities.Lifecycle.Updatable {

    private final GlfwRuntime glfwRuntime = new GlfwRuntime();
    private Window mainWindow;
    private ApplicationLoop applicationLoop;
    private boolean initialized;

    public void destroy() throws IOException {
        close();
    }

    @Override
    public int initialize() throws IOException {
        if (initialized) {
            LOGGER.warn("Has initialized, initialize() called twice");
            return glfwRuntime.initialize();
        }

        // 先准备配置，此时尚未申请原生窗口资源。
        WindowConfig mainWindowConfig = new WindowConfig (
                "Escape From Lily",
                new Vector2i(800, 600),
                null, null, null,
                true,
                true,
                false,
                true,
                true,
                true,
                false,
                false,
                true,
                false
        );
        FramebufferConfig mainFramebufferConfig
                = FramebufferConfig.defaults();
        OpenGLContextConfig mainContextConfig
                = OpenGLContextConfig.defaults();


        boolean success = false;

        try {
            if (glfwRuntime.initialize() != 0) {
                LOGGER.error("Failed to initialize GLFW");
                return -1;
            }

            mainWindow = new Window(
                    glfwRuntime,
                    mainWindowConfig,
                    mainFramebufferConfig,
                    mainContextConfig
            );

            if (mainWindow.initialize() != 0) {
                LOGGER.error("Failed to initialize main window");
                return -1;
            }

            // 后续在这里初始化渲染器等依赖窗口的对象。
            applicationLoop = new ApplicationLoop(
                    glfwRuntime, mainWindow, new Renderer(), this::update
            );

            LOGGER.info("Application initialized");
            initialized = true;
            success = true;
            return 0;
        } finally {
            if (!success) {
                close();
            }
        }
    }

    public void requestExit() {
        requireInitialized();
        mainWindow.requestClose();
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
            if (mainWindow != null)
                mainWindow.close();
        } finally {
            applicationLoop = null;
            mainWindow = null;
            initialized = false;
            glfwRuntime.close();
        }
    }

    private void requireInitialized() {
        if (!initialized
                || !glfwRuntime.isInitialized()
                || mainWindow == null) {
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
    public int run() {
        requireInitialized();
        return applicationLoop.run();
    }

    @Override
    public int update() {
        return 0;
    }


}

