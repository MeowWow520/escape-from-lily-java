// ------------------------------------------------------------
// moe.meowwow520.efl.window.WindowManager
// Created by MeowWow520 on 2026-12-14 at 00:08
//
// Class WindowManager:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.window;

import moe.meowwow520.efl.base.BaseObject;

import java.util.HashMap;
import java.util.Map;

public class WindowManager extends BaseObject {
    private final Map<Long, Window> windows = new HashMap<>();

    private Window mainWindow;
}

