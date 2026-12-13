// ------------------------------------------------------------
// moe.meowwow520.efl.window.Window
// Created by MeowWow520 on 2026-12-13 at 23:07
//
// Class Window:
// Description: This is a window creator
// ------------------------------------------------------------

package moe.meowwow520.efl.window;

import org.lwjgl.opengl.GL;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Window implements AutoCloseable {

    private static final Logger LOGGER =
            LogManager.getLogger(Window.class);

    private long handle = NULL;

    public Window(int width, int height, String title) {

        glfwDefaultWindowHints();

        // Window and OpenGL properties
        glfwWindowHint(GLFW_VISIBLE,   GLFW_TRUE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 2);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        // NanoVG requires a stencil buffer
        glfwWindowHint(GLFW_STENCIL_BITS, 8);

        // Create window
        handle = glfwCreateWindow(
                width, height, title, NULL, NULL
        );

        if (handle == NULL) {
            throw new IllegalStateException(
                    "Failed to create GLFW window."
            );
        }

        try {
            // Initialize OpenGL context
            glfwMakeContextCurrent(handle);
            GL.createCapabilities();

            // Enable Vsync
            glfwSwapInterval(1);

            // Initialize viewport
            int[] framebufferWidth = new int[1];
            int[] framebufferHeight = new int[1];

            glfwGetFramebufferSize(
                    handle, framebufferWidth, framebufferHeight
            );

            glViewport(0, 0,
                    framebufferWidth[0], framebufferHeight[0]);

            // Handle framebuffer resizing
            glfwSetFramebufferSizeCallback(handle, (window, w, h) -> {
                glViewport(0, 0, w, h);
            });


            glfwShowWindow(handle);

            LOGGER.info("Window created: {} x {}", width, height);
            LOGGER.info("OpenGL version: {}", glGetString(GL_VERSION));
        } catch (RuntimeException | Error e) {
            close();
            throw e;
        }
    }

    public long getHandle() {
        return handle;
    }

    public boolean shouldClose() {
        return glfwWindowShouldClose(handle);
    }

    public void swapBuffers() {
        glfwSwapBuffers(handle);
    }

    public void setTitle(String title) {
        glfwSetWindowTitle(handle, title);
    }

    @Override
    public void close() {
        if (handle != NULL) {

            // Free GLFW callbacks
            glfwFreeCallbacks(handle);

            // Detach OpenGL context
            glfwMakeContextCurrent(NULL);

            // Clear OpenGL capabilities
            //noinspection DataFlowIssue
            GL.setCapabilities(null);

            // Destroy window
            glfwDestroyWindow(handle);

            handle = NULL;

            LOGGER.debug("Window destroyed.");
        }
    }
}

