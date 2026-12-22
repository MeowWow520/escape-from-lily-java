// ------------------------------------------------------------
// moe.meowwow520.efl.scenes.Scene
// 由 MeowWow520 在 2026-12-22 23:03 创建
//
// 类 Scene:
// 描述:
// ------------------------------------------------------------

package moe.meowwow520.efl.scenes;

import moe.meowwow520.efl.base.BaseObject;
import moe.meowwow520.efl.base.Capabilities;
import moe.meowwow520.efl.graphics.Renderer;

import java.io.Closeable;

public class Scene extends BaseObject
        implements
        Closeable,
        Capabilities.Lifecycle.Initializable,
        Capabilities.Lifecycle.EventHandler,
        Capabilities.Lifecycle.Updatable,
        Capabilities.Lifecycle.Renderable {


    @Override
    public int handleEvents() {
        for (BaseObject child : getChildren()) {
            if (child instanceof Capabilities.Lifecycle.EventHandler handler) {
                int result = handler.handleEvents();
                if (result != 0) return result;
            }
        }
        return 0;
    }

    @Override
    public int update() {
        for (BaseObject child : getChildren()) {
            if (child instanceof Capabilities.Lifecycle.Updatable updatable) {
                int result = updatable.update();
                if (result != 0) return result;
            }
        }
        return 0;
    }

    @Override
    public void render(Renderer renderer) {
        for (BaseObject child : getChildren()) {
            if (child instanceof Capabilities.Lifecycle.Renderable renderable) {
                renderable.render(renderer);
            }
        }
    }

    @Override
    public void close() {

    }

}

