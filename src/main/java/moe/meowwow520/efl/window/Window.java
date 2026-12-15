// ------------------------------------------------------------
// moe.meowwow520.efl.window.Window
// Created by MeowWow520 on 2026-12-13 at 23:07
//
// Class Window:
// Description: This is a window creator
// ------------------------------------------------------------

package moe.meowwow520.efl.window;

import moe.meowwow520.efl.base.Object;
import moe.meowwow520.efl.window.config.WindowConfig;
import moe.meowwow520.efl.window.context.OpenGLContext;

import java.io.IOException;

import static org.lwjgl.system.MemoryUtil.NULL;


public class Window extends Object
        implements AutoCloseable {
    private long handle = NULL;

    private final WindowConfig config;
    private final WindowState state;

    private OpenGLContext context;

    public Window(WindowConfig config, WindowState state) {
        this.config = config;
        this.state = state;
    }
}

