package moe.meowwow520.efl;

import moe.meowwow520.efl.base.BaseObject;
import moe.meowwow520.efl.core.ApplicationContext;
import moe.meowwow520.efl.base.Capabilities;
import moe.meowwow520.efl.core.ApplicationManager;
import moe.meowwow520.efl.scenes.Scene;
import moe.meowwow520.efl.graphics.Renderer;
import moe.meowwow520.efl.window.GlfwRuntime;
import moe.meowwow520.efl.window.Window;
import moe.meowwow520.efl.window.config.FramebufferConfig;
import moe.meowwow520.efl.window.config.OpenGLContextConfig;
import moe.meowwow520.efl.window.config.WindowConfig;
import org.joml.Vector2i;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** 无需桌面或原生 GLFW 的回归检查；编译后直接运行 main。 */
public final class ContextRegression {
    public static void main(String[] args) throws IOException {
        var runtime = new FakeRuntime();
        try (var manager = new ApplicationManager(runtime) {
            @Override protected Window createMainWindow() {
                return new FakeWindow(getApplicationContext());
            }
        }) {
            check(manager.initialize() == 0, "Manager initialization");
            checkContext(manager, runtime);
            checkFrames(manager, runtime);
        }
        System.out.println("PASS: context, frame timing, scene dispatch, multiple windows and cleanup");
    }

    private static void checkContext(ApplicationManager manager, FakeRuntime runtime) {
        var context = manager.getApplicationContext();
        var clock = context.getFrameClock();
        runtime.onWait = () -> check(!clock.isInFrame(), "Waiting outside frame timing");
        check(clock.getContext() == context, "Clock belongs to shared context");
        expect(IllegalStateException.class, clock::endFrame);
        clock.beginFrame();
        check(clock.getDeltaSeconds() == 0, "First frame delta");
        expect(IllegalStateException.class, clock::beginFrame);
        expect(IllegalStateException.class, clock::reset);
        clock.endFrame();
        check(clock.getWorkSeconds() == (clock.getFrameEndNanos()
                - clock.getFrameStartNanos()) / 1_000_000_000.0, "Work duration");
        long previousStart = clock.getFrameStartNanos();
        clock.beginFrame();
        check(clock.getDeltaSeconds() == (clock.getFrameStartNanos()
                - previousStart) / 1_000_000_000.0, "Start-to-start delta");
        clock.endFrame();
        clock.reset();
        clock.beginFrame();
        check(clock.getDeltaSeconds() == 0, "Reset removes paused time");
        clock.endFrame();
        var first = manager.getMainWindow();
        var second = new FakeWindow(context);
        check(context.getWindow(first.getUuid()) == first, "UUID lookup");
        expect(IllegalArgumentException.class, () -> context.registerWindow(first));
        expect(UnsupportedOperationException.class, () -> context.getWindows().clear());
        var other = new ApplicationContext(runtime);
        expect(IllegalArgumentException.class, () -> other.registerWindow(first));

        var panel = new BaseObject();
        var button = new BaseObject();
        panel.addChild(button);
        first.addChild(panel);
        check(button.getWindow() == first, "Inherited window");
        check(button.getContext() == context, "Inherited context");
        expect(IllegalArgumentException.class, () -> button.addChild(panel));
        second.addChild(panel);
        check(button.getWindow() == second, "Reparented window");
        check(first.getChildren().isEmpty(), "Old parent detached");
        expect(IllegalStateException.class, () -> button.attachContext(other));
        second.removeChild(panel);
        expect(IllegalStateException.class, button::getWindow);
        check(button.getContext() == null, "Detached context");
        second.addChild(panel);
        var foreign = new BaseObject();
        foreign.attachContext(other);
        expect(IllegalStateException.class, () -> panel.addChild(foreign));
        check(foreign.getParent() == null, "Rejected attachment is atomic");
    }

    private static void checkFrames(ApplicationManager manager, FakeRuntime runtime) {
        var context = manager.getApplicationContext();
        var clock = context.getFrameClock();
        var first = (FakeWindow) manager.getMainWindow();
        var second = new FakeWindow(context);
        context.registerWindow(second);
        var calls = new ArrayList<String>();
        addProbe(first, "A", calls);
        addProbe(first, "B", calls);
        addProbe(second, "C", calls);
        runtime.onPoll = () -> {
            check(!clock.isInFrame(), "Poll outside frame timing");
            if (runtime.polls == 2) first.requestClose();
            if (runtime.polls == 3) second.requestClose();
            if (runtime.polls > 3) throw new AssertionError("Loop did not stop");
        };
        manager.run();
        check(calls.equals(List.of("event A", "event B", "event C",
                "update A", "update B", "update C", "render A", "render B", "render C",
                "event C", "update C", "render C")), "Phase order: " + calls);
        check(first.renders == 1 && second.renders == 2, "Clear once per window per frame");
        check(first.swaps == 1 && second.swaps == 2, "Swap once per window per frame");
        check(first.closed && second.closed, "Both windows released");
        check(context.getWindows().isEmpty(), "Closed windows unregistered");
        expect(IllegalArgumentException.class, () -> context.getWindow(first.getUuid()));
        check(!clock.isInFrame(), "Normal loop exit ends frame");

        var extra = new FakeWindow(context);
        context.registerWindow(extra);
        runtime.polls = 0;
        runtime.onPoll = () -> {
            if (runtime.polls > 3) throw new AssertionError("Failed stage did not stop loop");
        };
        var failure = new Scene() {
            @Override public int handleEvents() { return runtime.polls == 1 ? 7 : 0; }
            @Override public int update() {
                check(runtime.polls != 1, "Event error skips update");
                if (runtime.polls == 2) return 8;
                throw new IllegalArgumentException("test update failure");
            }
        };
        extra.addScene(failure);
        manager.run();
        check(!clock.isInFrame() && runtime.polls == 1, "Event error ends frame");
        manager.run();
        check(!clock.isInFrame() && runtime.polls == 2, "Update error ends frame");
        expect(IllegalArgumentException.class, manager::run);
        check(!clock.isInFrame() && extra.renders == 0, "Exception ends frame without rendering");
        extra.removeScene(failure);

        runtime.polls = 0;
        runtime.onPoll = () -> {
            if (runtime.polls == 2) extra.getState().setMinimized(true);
            if (runtime.polls == 3) extra.getState().setMinimized(false);
            if (runtime.polls > 3) throw new AssertionError("Loop did not stop after update");
        };
        extra.addScene(new Scene() {
            @Override public int update() {
                check(clock.getDeltaSeconds() == 0, "First and resumed frame exclude idle wait");
                if (runtime.polls == 1) {
                    expect(IllegalStateException.class, manager::run);
                    return 0;
                }
                check(runtime.polls == 3, "No updates while minimized");
                extra.requestClose();
                return 0;
            }
        });
        manager.run();
        check(extra.closed && extra.renders == 1, "No drawing after update requests close");
        check(!clock.isInFrame(), "Frame ends even when update closes the last window");
    }

    private static void addProbe(Window window, String label, List<String> calls) {
        class Probe extends BaseObject implements Capabilities.Lifecycle.EventHandler,
                Capabilities.Lifecycle.Updatable, Capabilities.Lifecycle.Renderable {
            @Override public int handleEvents() {
                check(getWindow() == window, "Scene child inherits its window");
                check(context().getFrameClock().isInFrame(), "Handle events inside frame");
                calls.add("event " + label);
                return 0;
            }
            @Override public int update() {
                check(context().getFrameClock().isInFrame(), "Update inside frame");
                calls.add("update " + label);
                return 0;
            }
            @Override public void render(Renderer renderer) {
                check(renderer == window.getRenderer(), "Scene uses its window renderer");
                check(FakeWindow.current == window, "Render on correct context");
                calls.add("render " + label);
            }
        }
        var scene = new Scene();
        scene.addChild(new Probe());
        window.addScene(scene);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable failure) {
            if (type.isInstance(failure)) return;
            throw new AssertionError("Unexpected exception", failure);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }

    private static final class FakeRuntime extends GlfwRuntime {
        private int polls;
        private Runnable onPoll = () -> {};
        private Runnable onWait = () -> {};
        @Override public int initialize() { return 0; }
        @Override public void close() {}
        @Override public boolean isInitialized() { return true; }
        @Override public Thread getOwnerThread() { return Thread.currentThread(); }
        @Override public void pollEvents() { polls++; onPoll.run(); }
        @Override public void waitEventsTimeout(double seconds) {
            onWait.run();
            java.util.concurrent.locks.LockSupport.parkNanos((long) (seconds * 1_000_000_000));
        }
    }

    private static final class FakeWindow extends Window {
        private static FakeWindow current;
        private boolean requested;
        private boolean closed;
        private int renders;
        private int swaps;

        private FakeWindow(ApplicationContext context) {
            super(context, WindowConfig.defaults(), FramebufferConfig.defaults(),
                    OpenGLContextConfig.defaults());
            getState().setFramebufferSize(new Vector2i(800, 600));
        }
        private final Renderer fakeRenderer = new Renderer() {
            @Override public void render(int width, int height) {
                check(current == FakeWindow.this && !closed, "Clear on live current window");
                renders++;
            }
        };
        @Override public Renderer getRenderer() { return fakeRenderer; }
        @Override public int initialize() { return 0; }
        @Override public long getHandle() { return closed ? 0 : 1; }
        @Override public boolean shouldClose() { return requested; }
        @Override public void requestClose() { requested = true; }
        @Override public void makeContextCurrent() { current = this; }
        @Override public void swapBuffers() {
            check(current == this, "Swap targets current window");
            swaps++;
        }
        @Override public void close() { closed = true; }
    }
}
