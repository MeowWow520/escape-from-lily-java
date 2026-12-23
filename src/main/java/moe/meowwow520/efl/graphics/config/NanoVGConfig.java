// ------------------------------------------------------------
// moe.meowwow520.efl.graphics.config.NanoVGConfig
// 由 MeowWow520 在 2026-12-23 23:32 创建
//
// 类 NanoVGConfig:
// 描述:
// ------------------------------------------------------------

package moe.meowwow520.efl.graphics.config;

import static org.lwjgl.nanovg.NanoVGGL3.*;

public record NanoVGConfig(
        boolean antiAlias,
        boolean stencilStrokes,
        boolean debug
) {
    public static NanoVGConfig defaults() {
        return new NanoVGConfig(true, true, false);
    }

    public int toFlags() {
        int flags = 0;
        if (antiAlias)
            flags |= NVG_ANTIALIAS;
        if (stencilStrokes)
            flags |= NVG_STENCIL_STROKES;
        if (debug)
            flags |= NVG_DEBUG;
        return flags;
    }
}


