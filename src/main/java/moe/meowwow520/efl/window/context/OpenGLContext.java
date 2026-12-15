// ------------------------------------------------------------
// moe.meowwow520.efl.window.context.OpenGLContext
// Created by MeowWow520 on 2026-12-15 at 22:05
//
// Class OpenGLContext:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.window.context;

import lombok.Getter;
import org.lwjgl.opengl.GLCapabilities;

@Getter
public class OpenGLContext {

    private GLCapabilities capabilities;

    private String vendor;
    private String renderer;
    private String version;
    private String glslVersion;

}

