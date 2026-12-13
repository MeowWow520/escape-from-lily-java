// ------------------------------------------------------------
// moe.meowwow520.efl.Main
// Created by MeowWow520 on 2026-12-13 at 20:53
//
// Class Main:
// Description: The main entrypoint for the application
// ------------------------------------------------------------

package moe.meowwow520.efl;

import moe.meowwow520.efl.core.ApplicationManager;

public class Main {
    public static void main(String[] args) {
        ApplicationManager applicationmanager = new ApplicationManager();
        if (applicationmanager.initialized() == 0)
            IO.println("Hello escape-from-lily");
    }
}

