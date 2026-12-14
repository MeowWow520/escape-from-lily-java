// ------------------------------------------------------------
// moe.meowwow520.efl.base.Object
// Created by MeowWow520 on 2026-12-14 at 21:59
//
// Class Object:
// Description:
// ------------------------------------------------------------

package moe.meowwow520.efl.base;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;


public class Object implements
        AutoCloseable,
        Capabilities.Lifecycle.Runnable,
        Capabilities.Lifecycle.Initializable {
    // log4j2 logger
    protected final Logger LOGGER =
            LogManager.getLogger(getClass());

    @Override
    public void close() throws Exception { }

    @Override
    public int init() {
        LOGGER.info("Initializing Object");
        return 0;
    }
}

