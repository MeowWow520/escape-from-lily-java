// ------------------------------------------------------------
// moe.meowwow520.efl.base.Capabilities
// 由 MeowWow520 在 2026-12-14 22:08 创建
//
// 类 Capabilities:
// 描述:
// ------------------------------------------------------------

package moe.meowwow520.efl.base;

import moe.meowwow520.efl.graphics.Renderer;

import java.io.IOException;

public final class Capabilities {
    private Capabilities() { }

    public static class Lifecycle {
        public interface Initializable {
            default int initialize() throws IOException {
                return 0;
            }
        }
        public interface Updatable {
            default int update() {
                return 0;
            }
        }
        public interface Runnable {
            default void run() { }
        }

        public interface EventHandler {
            default int handleEvents() {
                return 0;
            };
        }
        public interface Renderable {
            default void render(Renderer renderer) { }
        }

    }

    public static class UI {
        public interface Clickable {
            default boolean onClick() {
                return false;
            }
        }
        public interface Hoverable {
            default boolean onHover() {
                return false;
            }
        }
    }
}

