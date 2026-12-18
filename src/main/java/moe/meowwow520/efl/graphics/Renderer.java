// ------------------------------------------------------------
// moe.meowwow520.efl.graphics.Renderer
// Created by MeowWow520 on 2026-12-14 at 00:08
//
// Class Renderer:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.graphics;

import static org.lwjgl.opengl.GL11.*;

public class Renderer {
    public void render(int framebufferWidth, int framebufferHeight) {
        if (framebufferWidth <= 0 || framebufferHeight <= 0) {
            return;
        }

        // OpenGL 使用 framebuffer 的像素尺寸，而不是窗口的逻辑尺寸。
        glViewport(0, 0, framebufferWidth, framebufferHeight);
        glClearColor(0.10f, 0.14f, 0.20f, 1.0f);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT | GL_STENCIL_BUFFER_BIT);
    }
}
