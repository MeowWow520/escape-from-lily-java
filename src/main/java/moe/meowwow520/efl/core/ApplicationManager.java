// ------------------------------------------------------------
// moe.meowwow520.efl.core.ApplicationManager
// Created by MeowWow520 on 2026-12-13 at 22:33
//
// Class ApplicationManager:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.core;

import moe.meowwow520.efl.window.Window;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import org.lwjgl.glfw.GLFWErrorCallback;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

public class ApplicationManager {

    private static final Logger LOGGER =
            LogManager.getLogger(ApplicationManager.class);

    private Window window;

    public int initialize() {
        GLFWErrorCallback.createPrint(System.err).set();

        glfwInitHint(GLFW_PLATFORM, GLFW_PLATFORM_X11);

        if (!glfwInit()) {
            LOGGER.error("Failed to initialize GLFW.");
            return -1;
        }
        LOGGER.info("GLFW initialized successfully.");

        try {
            window = new Window(
                    1280,
                    720,
                    "Escape From Lily"
            );
        } catch (RuntimeException | Error e) {
            glfwTerminate();
            throw e;
        }

        return 0;
    }

    public void run() {

        glClearColor(1.0f, 0.784f, 0.867f, 1.0f);

        while (!window.shouldClose()) {

            glfwPollEvents();

            glClear(GL_COLOR_BUFFER_BIT |
                    GL_STENCIL_BUFFER_BIT);

            window.swapBuffers();
        }
    }

    public void destroy() {

        if (window != null) {
            window.close();
            window = null;
        }

        glfwTerminate();

        LOGGER.info("Application destroyed.");
    }
}

