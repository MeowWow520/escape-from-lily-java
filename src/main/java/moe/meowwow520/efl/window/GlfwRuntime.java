// ------------------------------------------------------------
// moe.meowwow520.efl.window.GlfwRuntime
// Created by MeowWow520 on 2026-12-15 at 22:04
//
// Class GlfwRuntime:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.window;


import lombok.Getter;
import moe.meowwow520.efl.base.BaseObject;
import org.lwjgl.glfw.GLFWErrorCallback;

import static org.lwjgl.glfw.GLFW.*;

@Getter
public class GlfwRuntime extends BaseObject {

    private boolean initialized;

    private GLFWErrorCallback errorCallback;
    private Thread ownerThread;
    private int platform;
    private String version;

    public int initialize() {
        if (initialized) {
            requireOwnerThread();
            LOGGER.warn("Has initialized, initialize() called twice");
            return 0;
        }

        ownerThread = Thread.currentThread();
        LOGGER.info("Initializing GLFW");

        errorCallback = GLFWErrorCallback.create((code, description) ->
                LOGGER.error(
                        "GLFW error {}: {}",
                        code,
                        GLFWErrorCallback.getDescription(description)
                )
        );
        errorCallback.set();


        try {
            if (!glfwInit()) {
                LOGGER.error("GLFW initialization failed");
                releaseErrorCallback();
                ownerThread = null;
                return -1;
            }
            this.initialized = true;

            this.platform = glfwGetPlatform();
            this.version = glfwGetVersionString();
            LOGGER.info("GLFW initialized, version = {}, platform = {}",
                    version, platform);
            return 0;
        } catch (RuntimeException | Error failure) {
            if (initialized) {
                glfwTerminate();
                initialized = false;
            }
            releaseErrorCallback();
            ownerThread = null;
            throw failure;
        }
    }
    
    public void close() {
        if (ownerThread == null)
            return;
        requireOwnerThread();

        LOGGER.info("Closing GLFW");
        try {
            if (initialized)
                glfwTerminate();
        } finally {
            initialized = false;
            platform = 0;
            version = null;
            releaseErrorCallback();
            ownerThread = null;
        }
    }
    private void releaseErrorCallback() {
        if (errorCallback == null)
            return;
        GLFWErrorCallback previous = glfwSetErrorCallback(null);
        if (previous != null)
            previous.free();

        errorCallback = null;
    }

    private void requireOwnerThread() {
        if (Thread.currentThread() != ownerThread) {
            throw new IllegalStateException(
                    "GLFW operation must run on its initialization thread"
            );
        }
    }

    public int getPlatform() {
        if (!initialized) {
            throw new IllegalStateException(
                    "getPlatform() called failed: GLFW has not been initialized"
            );
        }
        return platform;
    }
    public String getVersion() {
        if (!initialized) {
            throw new IllegalStateException(
                    "getVersion() called failed: GLFW has not been initialized"
            );
        }
        return version;
    }
    public void pollEvents() {
        if (!initialized) {
            throw new IllegalStateException(
                    "pollEvents() called failed: GLFW has not been initialized"
            );
        }
        requireOwnerThread();
        glfwPollEvents();
    }

    public void waitEventsTimeout(double timeoutSeconds) {
        if (!initialized) {
            throw new IllegalStateException(
                    "waitEventsTimeout() called failed: GLFW has not been initialized"
            );
        }
        requireOwnerThread();
        if (!Double.isFinite(timeoutSeconds) || timeoutSeconds <= 0) {
            throw new IllegalArgumentException("Timeout must be finite and positive");
        }
        glfwWaitEventsTimeout(timeoutSeconds);
    }

}

