// ------------------------------------------------------------
// moe.meowwow520.efl.window.Window
// Created by MeowWow520 on 2026-12-13 at 23:07
//
// Class Window:
// Description: This is a window creator
// ------------------------------------------------------------

package moe.meowwow520.efl.window;

import lombok.Getter;
import moe.meowwow520.efl.base.BaseObject;
import moe.meowwow520.efl.base.Capabilities;
import moe.meowwow520.efl.core.ApplicationContext;
import moe.meowwow520.efl.scenes.Scene;
import moe.meowwow520.efl.graphics.Renderer;
import moe.meowwow520.efl.window.config.FramebufferConfig;
import moe.meowwow520.efl.window.config.OpenGLContextConfig;
import moe.meowwow520.efl.window.config.WindowConfig;
import moe.meowwow520.efl.window.context.OpenGLContext;
import moe.meowwow520.efl.window.enums.WindowMode;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.lwjgl.opengl.GL;

import java.io.Closeable;
import java.util.List;
import java.util.Objects;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryUtil.NULL;

@Getter
public class Window extends BaseObject
        implements
        Closeable,
        Capabilities.Lifecycle.Initializable,
        Capabilities.Lifecycle.EventHandler,
        Capabilities.Lifecycle.Updatable,
        Capabilities.Lifecycle.Renderable {

    private long handle = NULL;

    private final WindowConfig config;
    private final FramebufferConfig framebufferConfig;
    private final OpenGLContextConfig openGLContextConfig;

    private final WindowState state = new WindowState();
    private final Renderer renderer = new Renderer();
    private OpenGLContext openGLContext;

    public Window (
            ApplicationContext context,
            WindowConfig config,
            FramebufferConfig framebufferConfig,
            OpenGLContextConfig openGLContextConfig
    ) {
        attachContext(context);
        this.config = Objects.requireNonNull(config);
        this.framebufferConfig = Objects.requireNonNull(framebufferConfig);
        this.openGLContextConfig = Objects.requireNonNull(openGLContextConfig);
        LOGGER.info("Window() called");
    }

    private void requireRuntime() {
        if (!context().getGlfwRuntime().isInitialized()) {
            throw new IllegalStateException(
                    "requireRuntime() called failed: GLFW has not been initialized"
            );
        }
        if (Thread.currentThread() != context().getGlfwRuntime().getOwnerThread()) {
            throw new IllegalStateException(
                    "requireRuntime() called failed: Window operations must run on the GLFW owner thread"
            );
        }
    }

    /**
     * 应用 glfw 的 hits，包括 OpenGLContextConfig 的配置，
     * FramebufferConfig 的配置
     */
    private void applyWindowHints() {
        // WindowConfig
        hint(GLFW_RESIZABLE, config.resizable());
        hint(GLFW_VISIBLE, config.visible());
        hint(GLFW_MAXIMIZED, config.maximized());
        LOGGER.trace(
                "GLFW_RESIZABLE = {}; GLFW_VISIBLE = {}; GLFW_MAXIMIZED = {}",
                config.resizable(), config.visible(), config.maximized()
        );
        hint(GLFW_FOCUSED, config.focused());
        hint(GLFW_DECORATED, config.decorated());
        hint(GLFW_FLOATING, config.floating());
        LOGGER.trace(
                "GLFW_FOCUSED = {}; GLFW_DECORATED = {}; GLFW_FLOATING = {}",
                config.focused(), config.decorated(), config.floating()
        );
        hint(GLFW_AUTO_ICONIFY, config.autoIconify());
        hint(GLFW_FOCUS_ON_SHOW, config.focusOnShow());
        hint(GLFW_SCALE_TO_MONITOR, config.scaleToMonitor());
        LOGGER.trace(
                "GLFW_AUTO_ICONIFY = {}; GLFW_FOCUS_ON_SHOW = {}; GLFW_SCALE_TO_MONITOR = {}",
                config.autoIconify(), config.focusOnShow(), config.scaleToMonitor()
        );

        // NOTE: Wayland 的窗口位置由合成器管理。
        if (!config.fullscreen()
                && config.position() != null
                && context().getGlfwRuntime().getPlatform() != GLFW_PLATFORM_WAYLAND) {
            glfwWindowHint(GLFW_POSITION_X, config.position().x);
            glfwWindowHint(GLFW_POSITION_Y, config.position().y);
            LOGGER.trace("Wayland GLFW_POSITION_XY = ({}, {}) ",
                    config.position().x, config.position().y
            );
        }

        // OpenGLContextConfig
        glfwWindowHint(GLFW_CLIENT_API, GLFW_OPENGL_API);
        LOGGER.trace("GLFW_CLIENT_API = GLFW_OPENGL_API");
        glfwWindowHint(
                GLFW_CONTEXT_VERSION_MAJOR,
                openGLContextConfig.versionMajor()
        );
        glfwWindowHint(
                GLFW_CONTEXT_VERSION_MINOR,
                openGLContextConfig.versionMinor()
        );
        LOGGER.trace("GLFW_CONTEXT_VERSION is {}.{}" ,
                openGLContextConfig.versionMajor(),
                openGLContextConfig.versionMinor()
        );

        // TODO: 添加 trace 日志
        glfwWindowHint(
                GLFW_OPENGL_PROFILE,
                switch (openGLContextConfig.profile()) {
                    case CORE -> GLFW_OPENGL_CORE_PROFILE;
                }
        );

        hint(GLFW_OPENGL_FORWARD_COMPAT, openGLContextConfig.forwardCompatible());
        hint(GLFW_CONTEXT_DEBUG, openGLContextConfig.debugContext());
        hint(GLFW_CONTEXT_NO_ERROR, openGLContextConfig.noError());
        LOGGER.trace(
                "GLFW_OPENGL_FORWARD_COMPAT = {}; GLFW_CONTEXT_DEBUG = {}; GLFW_CONTEXT_NO_ERROR = {}",
                openGLContextConfig.forwardCompatible(),
                openGLContextConfig.debugContext(),
                openGLContextConfig.noError()
        );

        // FramebufferConfig
        glfwWindowHint(GLFW_RED_BITS, framebufferConfig.redBits());
        glfwWindowHint(GLFW_GREEN_BITS, framebufferConfig.greenBits());
        glfwWindowHint(GLFW_BLUE_BITS, framebufferConfig.blueBits());
        glfwWindowHint(GLFW_ALPHA_BITS, framebufferConfig.alphaBits());
        final int hex =
                (framebufferConfig.redBits()   << 24) |
                (framebufferConfig.greenBits() << 16) |
                (framebufferConfig.blueBits()  << 8 ) |
                 framebufferConfig.alphaBits();
        LOGGER.trace("GLFW_BITS rgba = 0x{}", Integer.toHexString(hex).toUpperCase());
        glfwWindowHint(GLFW_DEPTH_BITS, framebufferConfig.depthBits());
        glfwWindowHint(GLFW_STENCIL_BITS, framebufferConfig.stencilBits());
        glfwWindowHint(GLFW_SAMPLES, framebufferConfig.samples());
        LOGGER.trace(
                "GLFW_DEPTH_BITS = 0x{}; GLFW_STENCIL_BITS = 0x{}; GLFW_SAMPLES = 0x{}",
                Integer.toHexString(framebufferConfig.depthBits()).toUpperCase(),
                Integer.toHexString(framebufferConfig.stencilBits()).toUpperCase(),
                Integer.toHexString(framebufferConfig.samples()).toUpperCase()

        );
        hint(GLFW_DOUBLEBUFFER, framebufferConfig.doubleBuffer());
        hint(GLFW_SRGB_CAPABLE, framebufferConfig.sRGB());
        hint(GLFW_TRANSPARENT_FRAMEBUFFER, framebufferConfig.transparent());
        hint(GLFW_SCALE_FRAMEBUFFER, framebufferConfig.scaleFramebuffer());
        LOGGER.trace(
                "GLFW_DOUBLEBUFFER = {}; GLFW_SRGB_CAPABLE = {}; " +
                        "GLFW_TRANSPARENT_FRAMEBUFFER = {}; GLFW_SCALE_FRAMEBUFFER = {}",
                framebufferConfig.doubleBuffer(),
                framebufferConfig.sRGB(),
                framebufferConfig.transparent(),
                framebufferConfig.scaleFramebuffer()
        );
        LOGGER.info("Applied WindowHits, set logger to trace to trace hits");
    }

    private static void hint(int name, boolean enabled) {
        glfwWindowHint(name, enabled ? GLFW_TRUE : GLFW_FALSE);
    }

    private void applySizeLimits() {
        Vector2i min = config.minSize();
        Vector2i max = config.maxSize();
        glfwSetWindowSizeLimits(
                handle,
                (min == null) ? GLFW_DONT_CARE : min.x,
                (min == null) ? GLFW_DONT_CARE : min.y,
                (max == null) ? GLFW_DONT_CARE : max.x,
                (max == null) ? GLFW_DONT_CARE : max.y
        );
        LOGGER.trace("Apply window size limit");
    }

    // NOTE: 这是什么？
    @SuppressWarnings("resource")
    private void registerCallbacks() {

        // 窗口内容区域的尺寸变化。
        var previousSize = glfwSetWindowSizeCallback(
                handle, (window, width, height) -> {
            state.setSize(new Vector2i(width, height));
        });
        if (previousSize != null) {
            previousSize.free();
        }

        // 实际绘图区域的像素尺寸变化。
        var previousFramebufferSize = glfwSetFramebufferSizeCallback(
                handle, (window, width, height) -> {
            state.setFramebufferSize(new Vector2i(width, height));
        });
        if (previousFramebufferSize != null) {
            previousFramebufferSize.free();
        }

        // 窗口获得或失去键盘输入焦点。
        var previousFocus = glfwSetWindowFocusCallback(handle, (window, focused) -> {
            state.setFocused(focused);
        });
        if (previousFocus != null) {
            previousFocus.free();
        }

        // 设置最小化最大话
        var previousIconify = glfwSetWindowIconifyCallback(handle, (window, iconified) -> {
           state.setMinimized(iconified);
        });
        if (previousIconify != null) {
            previousIconify.free();
        }

        var previousMaximize = glfwSetWindowMaximizeCallback(handle, (window, maximized) -> {
            state.setMaximized(maximized);
        });
        if (previousMaximize != null) {
            previousMaximize.free();
        }

        // 设置是否被点击？
        var previousCursorEnter = glfwSetCursorEnterCallback(handle, (window, entered) -> {
            state.setHovered(entered);
        });
        if (previousCursorEnter != null) {
            previousCursorEnter.free();
        }

        // Wayland 设置窗口位置
        if (context().getGlfwRuntime().getPlatform() != GLFW_PLATFORM_WAYLAND) {
            var previousPosition = glfwSetWindowPosCallback(handle, (window, x, y) -> {
                state.setPosition(new Vector2i(x, y));
            });
            if (previousPosition != null) {
                previousPosition.free();
            }
        }

        // 内容缩放变化
        var previousContentScale = glfwSetWindowContentScaleCallback(handle, (window, xScale, yScale) -> {
            state.setContentScale(new Vector2f(xScale, yScale));
            LOGGER.debug("Window content scale changed to {}, {}",
                    xScale, yScale);
        });
        if (previousContentScale != null) {
            previousContentScale.free();
        }

    }

    private void destroyNativeWindow() {
        if (handle == NULL)
            return;
        final long handleCopy = handle;
        if (glfwGetCurrentContext() == handle) {
            glfwMakeContextCurrent(NULL);
            GL.setCapabilities(null);
        }

        glfwFreeCallbacks(handle);
        glfwDestroyWindow(handle);

        handle = NULL;
        openGLContext = null;
        LOGGER.info("Destroyed native window: pre-handle is 0x{}",
                Long.toHexString(handleCopy).toUpperCase()
        );
    }

    private void initializeState() {
        requireRuntime();

        if (handle == NULL)
            throw new IllegalStateException(
                    "initializeState() called failed: Window has not been created"
            );
        state.setTitle(config.title());
        // 数组用于接收 GLFW 写回的结果。
        int[] width = new int[1];
        int[] height = new int[1];
        glfwGetWindowSize(handle, width, height);
        state.setSize(new Vector2i(width[0], height[0]));
        LOGGER.trace("Title = {}, Size = ({}, {})",
                state.getTitle(), width, height
        );
        glfwGetFramebufferSize(handle, width, height);
        state.setFramebufferSize(
                new Vector2i(width[0], height[0])
        );

        float[] scaleX = new float[1];
        float[] scaleY = new float[1];
        glfwGetWindowContentScale(handle, scaleX, scaleY);
        state.setContentScale(
                new Vector2f(scaleX[0], scaleY[0])
        );
        LOGGER.trace("FramebufferSize = ({}, {}); WindowContentScale = ({}, {})",
                width, height, scaleX, scaleY
        );

        // NOTE: Wayland 使用另一中接口
        if (context().getGlfwRuntime().getPlatform() == GLFW_PLATFORM_WAYLAND) {
            state.setPosition(null);
            LOGGER.trace("Wayland set pos");
        } else {
            int[] x = new int[1];
            int[] y = new int[1];
            glfwGetWindowPos(handle, x, y);
            state.setPosition(new Vector2i(x[0], y[0]));
            LOGGER.trace("WindowPos = ({}, {})", x, y);
        }

        // 设置窗口状态
        state.setVisible(
                glfwGetWindowAttrib(handle, GLFW_VISIBLE) == GLFW_TRUE
        );
        state.setFocused(
                glfwGetWindowAttrib(handle, GLFW_FOCUSED) == GLFW_TRUE
        );
        state.setMaximized(
                glfwGetWindowAttrib(handle, GLFW_MAXIMIZED) == GLFW_TRUE
        );
        state.setMinimized(
                glfwGetWindowAttrib(handle, GLFW_ICONIFIED) == GLFW_TRUE
        );
        state.setHovered(
                glfwGetWindowAttrib(handle, GLFW_HOVERED) == GLFW_TRUE
        );
        state.setMode(
                glfwGetWindowMonitor(handle) == NULL
                        ? WindowMode.WINDOWED
                        : WindowMode.FULLSCREEN
        );
        LOGGER.trace("WindowAttrib set, for more see pre trace");
        LOGGER.info("Initialize WindowState, set logger to trace to trace details");
    }

    @Override
    public int initialize() {
        requireRuntime();
        if (handle != NULL)
            return 0;

        try {
            // GLFW 创建提示是全局状态，每次创建窗口前重新设置。
            glfwDefaultWindowHints();
            applyWindowHints();

            // 创建监视器，并检查是否支持全屏
            long monitor = NULL;
            if (config.fullscreen()) {
                monitor = glfwGetPrimaryMonitor();
                if (monitor == NULL) {
                    LOGGER.error("No primary monitor is available");
                    return -1;
                }
            }
            // 创建窗口
            handle = glfwCreateWindow(
                    config.size().x,
                    config.size().y,
                    config.title(),
                    monitor,
                    NULL
            );
            if (handle == NULL) {
                LOGGER.error("Failed to create window");
                return -1;
            }

            applySizeLimits();

            // NOTE: 这些配置影响的是这个窗口关联的 OpenGL 上下文。
            // TODO: 为什么我们要有一个这个类？
            // 创建 OpenGLContext
            openGLContext = new OpenGLContext();
            openGLContext.initialize(handle, openGLContextConfig);

            // 注册回调
            registerCallbacks();
            initializeState();

            LOGGER.info("Window initialized, handle = 0x{}",
                    Long.toHexString(handle).toUpperCase()
            );
            return 0;
        } catch (RuntimeException | Error failure) {
            destroyNativeWindow();
            throw failure;
        }
    }

    private void requireCreated() {
        requireRuntime();
        if (handle == NULL)
            throw new IllegalStateException(
                    "requireCreated() called failed: Window has not been created"
            );
    }

    public boolean shouldClose() {
        requireCreated();
        return glfwWindowShouldClose(handle);
    }

    public void requestClose() {
        LOGGER.info("Requested close: Window 0x{} will close",
                Long.toHexString(handle).toUpperCase()
        );
        requireCreated();
        glfwSetWindowShouldClose(handle, true);
    }

    /** 切换原生 OpenGL 上下文及 LWJGL 对应的函数能力表。 */
    public void makeContextCurrent() {
        requireCreated();
        glfwMakeContextCurrent(handle);
        GL.setCapabilities(openGLContext.getCapabilities());
    }

    public void swapBuffers() {
        requireCreated();
        glfwSwapBuffers(handle);
    }

    @Override
    public void close() {
        final long handleCopy = handle;
        if (handle == NULL)
            return;
        requireRuntime();
        destroyNativeWindow();
        LOGGER.info("Window 0x{} closed",
                Long.toHexString(handleCopy).toUpperCase()
        );
    }

    public void addScene(Scene scene) {
        addChild(scene);
    }

    public void removeScene(Scene scene) {
        removeChild(scene);
    }

    public List<Scene> getScenes() {
        return getChildren().stream()
                .filter(Scene.class::isInstance)
                .map(Scene.class::cast)
                .toList();
    }

    @Override
    public int handleEvents() {
        for (Scene scene : getScenes()) {
            int result = scene.handleEvents();
            if (result != 0) return result;
        }
        return 0;
    }

    @Override
    public int update() {
        for (Scene scene : getScenes()) {
            int result = scene.update();
            if (result != 0) return result;
        }
        return 0;
    }

    public void render() {
        makeContextCurrent();

        var size = state.getFramebufferSize();

        Renderer target = getRenderer();
        target.render(size.x, size.y);
        render(target);
        swapBuffers();
    }

    @Override
    public void render(Renderer renderer) {
        for (Scene scene : getScenes()) {
            scene.render(renderer);
        }
    }

}

