// ------------------------------------------------------------
// moe.meowwow520.efl.window.WindowState
// Created by MeowWow520 on 2026-12-15 at 22:04
//
// Class WindowState:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.window;

import lombok.Getter;
import lombok.Setter;
import moe.meowwow520.efl.window.enums.WindowMode;
import org.joml.Vector2f;
import org.joml.Vector2i;

@Getter
@Setter
public class WindowState {
    private String title;

    private Vector2i size;
    private Vector2i position;
    private Vector2i framebufferSize;

    private Vector2f contentScale;

    private boolean visible;
    private boolean focused;
    private boolean maximized;
    private boolean minimized;
    private boolean hovered;

    private WindowMode mode;
}

