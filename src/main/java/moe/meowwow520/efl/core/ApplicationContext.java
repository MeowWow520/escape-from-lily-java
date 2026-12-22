package moe.meowwow520.efl.core;

import lombok.Getter;
import moe.meowwow520.efl.window.GlfwRuntime;
import moe.meowwow520.efl.window.Window;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** 应用共享资源与窗口注册表；窗口生命周期由 Manager 管理。 */
@Getter
public final class ApplicationContext {
    private final GlfwRuntime glfwRuntime;
    private final Map<UUID, Window> windows = new LinkedHashMap<>();
    private final FrameClock frameClock = new FrameClock();

    public ApplicationContext(GlfwRuntime glfwRuntime) {
        this.glfwRuntime = Objects.requireNonNull(glfwRuntime);
        frameClock.attachContext(this);
    }

    public void registerWindow(Window window) {
        requireOwnerThread();
        Objects.requireNonNull(window, "window");
        if (window.getContext() != this) {
            throw new IllegalArgumentException("Window belongs to another application context");
        }
        if (windows.putIfAbsent(window.getUuid(), window) != null) {
            throw new IllegalArgumentException(
                    "Window %s is already registered".formatted(window.getUuid()));
        }
    }

    public Window getWindow(UUID id) {
        requireOwnerThread();
        Window window = windows.get(Objects.requireNonNull(id, "id"));
        if (window == null) {
            throw new IllegalArgumentException("Window %s is not registered".formatted(id));
        }
        return window;
    }

    // 返回快照，调用方不能绕过注册检查修改集合。
    public List<Window> getWindows() {
        requireOwnerThread();
        return List.copyOf(windows.values());
    }

    public void unregisterWindow(UUID id) {
        requireOwnerThread();
        windows.remove(Objects.requireNonNull(id, "id"));
    }

    private void requireOwnerThread() {
        Thread owner = glfwRuntime.getOwnerThread();
        if (owner != null && owner != Thread.currentThread()) {
            throw new IllegalStateException("Window registry must be used on the GLFW owner thread");
        }
    }
}
