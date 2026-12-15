// ------------------------------------------------------------
// moe.meowwow520.efl.window.config.FramebufferConfig
// Created by MeowWow520 on 2026-12-15 at 22:05
//
// Class FramebufferConfig:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.window.config;

import java.util.Map;

public record FramebufferConfig(
        int redBits,
        int greenBits,
        int blueBits,
        int alphaBits,

        int depthBits,
        int stencilBits,
        int samples,

        boolean doubleBuffer,
        boolean sRGB,
        boolean transparent,
        boolean scaleFramebuffer
) {
    public FramebufferConfig {
        Map.of( "redBits", redBits,
                "greenBits", greenBits,
                "blueBits", blueBits,
                "alphaBits", alphaBits,
                "depthBits", depthBits,
                "stencilBits", stencilBits,
                "samples", samples
        ).forEach((name, value) -> {
            if (value < 0) {
                final String e = "Invalid: " + name + " cannot be negative(" + value + ")";
                throw new IllegalArgumentException(e);
            }
        });
    }
    public static FramebufferConfig defaults() {
        return new FramebufferConfig(
                8,8,8,8,
                24,8,0,
                true,
                false,
                false,
                true
        );
    }
}

