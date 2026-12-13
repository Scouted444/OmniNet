package com.omninet.apps;

import com.ultreon.devices.api.ApplicationManager;
import com.ultreon.devices.fabric.FabricApplicationRegistration;
import net.minecraft.util.Identifier;

/** Adds OmniNet's apps to every Devices Mod laptop (the Devices Mod calls this through its Fabric entrypoint). */
public class OmniNetApps implements FabricApplicationRegistration {
    @Override
    public void registerApplications() {
        ApplicationManager.registerApplication(new Identifier("omninet", "explorer"), () -> ExplorerApp::new, true);
        ApplicationManager.registerApplication(new Identifier("omninet", "site_builder"), () -> SiteBuilderApp::new, true);
        ApplicationManager.registerApplication(new Identifier("omninet", "clock"), () -> ClockApp::new, true);
        ApplicationManager.registerApplication(new Identifier("omninet", "calculator"), () -> CalculatorApp::new, true);
        ApplicationManager.registerApplication(new Identifier("omninet", "coordinates"), () -> CoordinatesApp::new, true);
    }
}
