// ------------------------------------------------------------
// moe.meowwow520.efl.window.config.OpenGLContextConfig
// Created by MeowWow520 on 2026-12-15 at 21:20
//
// Class OpenGLContextConfig:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.window.config;

import moe.meowwow520.efl.window.enums.OpenGLProfile;

public record OpenGLContextConfig (
    int versionMajor,
    int versionMinor,

    boolean forwardCompatible,
    boolean debugContext,
    boolean noError,
    boolean vsync,

    OpenGLProfile profile
) {
    public OpenGLContextConfig {
        if (versionMajor <= 0 || versionMinor <= 0) {
            throw new IllegalArgumentException(
                    "Invalid OpenGL version: Major or Minor version can't be a negative"
            );
        }
        if (profile == null) {
            throw new IllegalArgumentException(
                    "Invalid OpenGLProfile: Not provide"
            );
        }
    }

    public static OpenGLContextConfig defaults() {
        return new OpenGLContextConfig(
                3,
                3,
                true,
                false,
                false,
                false,
                OpenGLProfile.CORE
        );
    }
}

