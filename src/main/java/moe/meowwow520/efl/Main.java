// ------------------------------------------------------------
// moe.meowwow520.efl.Main
// Created by MeowWow520 on 2026-12-13 at 22:32
//
// Class Main:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl;
import moe.meowwow520.efl.core.ApplicationManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;



public class Main {
    private static final Logger LOGGER =
            LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        ApplicationManager applicationManager
                = new ApplicationManager();
        if (applicationManager.initialize() != 0) {
            LOGGER.error("Failed to initialize window");
            return;
        }
        try {
            applicationManager.run();
        } finally {
            applicationManager.destroy();
        }
    }
}

