// ------------------------------------------------------------
// moe.meowwow520.efl.graphics.nanovg.NanoVGContext
// 由 MeowWow520 在 2026-12-23 00:13 创建
//
// 类 NanoVGContext:
// 描述: 管理与当前窗口的 OpenGL 上下文关联的 NanoVG 上下文。
// ------------------------------------------------------------

package moe.meowwow520.efl.graphics.nanovg;

import lombok.Getter;
import moe.meowwow520.efl.base.Capabilities;
import moe.meowwow520.efl.graphics.config.NanoVGConfig;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;

import java.io.Closeable;
import java.util.Objects;

import static org.lwjgl.glfw.GLFW.glfwGetCurrentContext;
import static org.lwjgl.nanovg.NanoVG.*;
import static org.lwjgl.nanovg.NanoVGGL3.*;
import static org.lwjgl.system.MemoryUtil.NULL;

/** 每个窗口独立持有，在对应的 OpenGL 上下文中创建、绘制和释放。 */
@Getter
public class NanoVGContext
        implements
        Closeable,
        Capabilities.Lifecycle.Initializable {

    private final NanoVGConfig config;
    private long handle = NULL;
    private boolean inFrame;

    private long ownerWindow = NULL;
    private Thread ownerThread;
    private GLCapabilities capabilities;

    public NanoVGContext(NanoVGConfig config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    public boolean isInitialized() {
        return handle != NULL;
    }

    @Override
    public int initialize() {
        if (isInitialized()) {
            requireInitialized();
            return 0;
        }

        long window = glfwGetCurrentContext();
        if (window == NULL) {
            throw new IllegalStateException("Make the window's OpenGL context current before initializing NanoVG");
        }
        GLCapabilities current = GL.getCapabilities();
        long created = nvgCreate(config.toFlags());
        if (created == NULL) {
            throw new IllegalStateException("Failed to create NanoVG context");
        }

        ownerWindow = window;
        ownerThread = Thread.currentThread();
        capabilities = current;
        handle = created;
        return 0;
    }

    /** width、height 为窗口逻辑尺寸，pixelRatio 为帧缓冲宽度与逻辑宽度之比。 */
    public void beginFrame(float width, float height, float pixelRatio) {
        requireInitialized();
        if (inFrame) {
            throw new IllegalStateException("A NanoVG frame is already active");
        }
        requirePositive("width", width);
        requirePositive("height", height);
        requirePositive("pixelRatio", pixelRatio);

        nvgBeginFrame(handle, width, height, pixelRatio);
        inFrame = true;
    }

    public void endFrame() {
        requireInFrame();
        nvgEndFrame(handle);
        inFrame = false;
    }

    public void cancelFrame() {
        requireInFrame();
        nvgCancelFrame(handle);
        inFrame = false;
    }

    private static void requirePositive(String name, float value) {
        if (!Float.isFinite(value) || value <= 0f) {
            throw new IllegalArgumentException(name + " must be finite and positive: " + value);
        }
    }

    private void requireInitialized() {
        if (!isInitialized()) {
            throw new IllegalStateException("NanoVG context has not been initialized");
        }
        if (Thread.currentThread() != ownerThread) {
            throw new IllegalStateException("NanoVG must run on its initialization thread");
        }
        if (glfwGetCurrentContext() != ownerWindow || GL.getCapabilities() != capabilities) {
            throw new IllegalStateException("The owning window's OpenGL context must be current");
        }
    }

    private void requireInFrame() {
        requireInitialized();
        if (!inFrame) {
            throw new IllegalStateException("No NanoVG frame is active");
        }
    }

    /** 在销毁原生窗口之前调用。未提交的绘制命令将被丢弃。 */
    @Override
    public void close() {
        if (!isInitialized()) return;
        requireInitialized();
        try {
            if (inFrame) nvgCancelFrame(handle);
        } finally {
            nvgDelete(handle);
            handle = NULL;
            inFrame = false;
            ownerWindow = NULL;
            ownerThread = null;
            capabilities = null;
        }
    }
}
