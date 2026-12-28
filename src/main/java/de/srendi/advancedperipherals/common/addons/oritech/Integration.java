package de.srendi.advancedperipherals.common.addons.oritech;

import dan200.computercraft.api.ComputerCraftAPI;

public class Integration implements Runnable {

    @Override
    public void run() {
        ComputerCraftAPI.registerGenericSource(new ReactorIntegration());
        ComputerCraftAPI.registerGenericSource(new MachineIntegration());
        ComputerCraftAPI.registerGenericSource(new DronePortIntegration());
        ComputerCraftAPI.registerGenericSource(new AcceleratorIntegration());
    }
}
