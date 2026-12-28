package de.srendi.advancedperipherals.common.addons.powah;

import owmii.powah.block.energycell.EnergyCellBlockEntity;
import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;

public class EnergyCellIntegration implements APGenericPeripheral {

    @Override
    public String getPeripheralType() {
        return "energy_cell";
    }

    @LuaFunction(mainThread = true)
    public final double getStoredEnergy(EnergyCellBlockEntity blockEntity) {
        return blockEntity.getEnergy().getEnergyStored();
    }

    @LuaFunction(mainThread = true)
    public final double getMaxEnergy(EnergyCellBlockEntity blockEntity) {
        return blockEntity.getEnergy().getMaxEnergyStored();
    }
}
