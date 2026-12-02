package com.herewhite.demo.test.window;

/** Uses the same demo configuration and controls, with only AppliancePlugin disabled. */
public class WindowNoAppliancePluginActivity extends WindowAppliancePluginActivity {

    @Override
    protected boolean usesAppliance() {
        return false;
    }
}
