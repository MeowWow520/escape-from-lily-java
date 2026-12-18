// ------------------------------------------------------------
// moe.meowwow520.efl.window.context.OpenGLContext
// Created by MeowWow520 on 2026-12-15 at 22:05
//
// Class OpenGLContext:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.window.context;


import lombok.Getter;
import moe.meowwow520.efl.base.BaseObject;
import moe.meowwow520.efl.base.Capabilities;
import moe.meowwow520.efl.window.config.OpenGLContextConfig;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.GL_SHADING_LANGUAGE_VERSION;

@Getter
public class OpenGLContext extends BaseObject {

    private GLCapabilities capabilities;

    private String vendor;
    private String renderer;
    private String version;
    private String glslVersion;


    public int initialize (
            long windowHandle,
            OpenGLContextConfig config
    ) {
        glfwMakeContextCurrent(windowHandle);

        capabilities = GL.createCapabilities();

        glfwSwapInterval(config.vsync() ? 1 : 0);

        vendor = glGetString(GL_VENDOR);
        renderer = glGetString(GL_RENDERER);
        version = glGetString(GL_VERSION);
        glslVersion = glGetString(GL_SHADING_LANGUAGE_VERSION);

        return 0;
    }
}

