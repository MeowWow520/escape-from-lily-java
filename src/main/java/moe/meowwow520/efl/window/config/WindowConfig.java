// ------------------------------------------------------------
// moe.meowwow520.efl.window.config.WindowConfig
// Created by MeowWow520 on 2026-12-15 at 15:59
//
// Class WindowConfig:
// Description: the config manager for window
// ------------------------------------------------------------

package moe.meowwow520.efl.window.config;

import org.joml.Vector2i;

public record WindowConfig (
        String title,

        Vector2i size,
        Vector2i minSize,
        Vector2i maxSize,
        Vector2i position,

        boolean resizable,
        boolean visible,
        boolean maximized,
        boolean focused,
        boolean decorated,
        boolean floating,
        boolean fullscreen,

        boolean autoIconify,
        boolean focusOnShow,
        boolean scaleToMonitor

) {
    public WindowConfig {
        // TODO: 完善更多初始化检查
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid title: title is blank"
            );
        }
        if (size.x <= 0 || size.y <= 0) {
            throw new IllegalArgumentException(
                    "Invalid size: size must be positive"
            );
        }
        if (minSize != null) {
            if (minSize.x <= 0 || minSize.y <= 0) {
                throw new IllegalArgumentException(
                        "Invalid minSize: minSize must be positive"
                );
            }
        }
        if (maxSize != null ) {
            if (maxSize.x < size.x || maxSize.y < size.y) {
                throw new IllegalArgumentException(
                        "Invalid maxSize: maxSize already lower than size"
                );
            }
        }
        if (minSize != null && maxSize != null
                && (maxSize.x < minSize.x || maxSize.y < minSize.y)) {
            throw new IllegalArgumentException(
                    "Maximum size must not be smaller than minimum size"
            );
        }
    }
    public static WindowConfig defaults() {
        return new WindowConfig (
                "Escape From Lily",
                new Vector2i(1960, 1080),
                null, null, null,
                true,
                true,
                false,
                true,
                true,
                true,
                false,
                false,
                true,
                false
        );
    }
}

