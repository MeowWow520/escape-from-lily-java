// ------------------------------------------------------------
// moe.meowwow520.efl.base.Capabilities
// Created by MeowWow520 on 2026-12-14 at 22:08
//
// Class Capabilities:
// Description: A Union of used implements
// ------------------------------------------------------------

package moe.meowwow520.efl.base;

public final class Capabilities {
    private Capabilities() { }

    public static class Lifecycle {
        public interface Initializable {
            default int initialize() {
                return 0;
            }
        }
        public interface Updatable {
            default int update() {
                return 0;
            }
        }
        public interface Runnable {
            default int run() {
                return 0;
            }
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

