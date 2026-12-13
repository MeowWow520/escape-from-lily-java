// ------------------------------------------------------------
// moe.meowwow520.efl.config.WindowConfig
// Created by MeowWow520 on 2026-12-14 at 00:08
//
// Class WindowConfig:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.config;

import org.joml.Vector2i;

public record WindowConfig(
        float frame,
        boolean running,
        boolean resizable,
        boolean maximized,
        boolean vsync,
        boolean reachMinSize,
        String windowTitle,
        Vector2i originalSize,
        Vector2i resizedSize,
        Vector2i minSize
) { }

