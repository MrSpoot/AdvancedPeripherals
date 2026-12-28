package de.srendi.advancedperipherals.common.addons.powah;

import owmii.powah.block.solar.SolarBlockEntity;
import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;

public class SolarPanelIntegration implements APGenericPeripheral {

    @Override
    public String getPeripheralType() {
        return "solar_panel";
    }

    @LuaFunction(mainThread = true)
    public final double getStoredEnergy(SolarBlockEntity blockEntity) {
        return blockEntity.getEnergy().getEnergyStored();
    }

    @LuaFunction(mainThread = true)
    public final double getMaxEnergy(SolarBlockEntity blockEntity) {
        return blockEntity.getEnergy().getMaxEnergyStored();
    }

    @LuaFunction
    public final boolean canSeeSky(SolarBlockEntity blockEntity) {
        return blockEntity.canSeeSky();
    }

}
