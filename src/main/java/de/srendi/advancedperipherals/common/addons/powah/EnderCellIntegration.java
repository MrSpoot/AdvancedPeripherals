package de.srendi.advancedperipherals.common.addons.powah;

import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;
import owmii.powah.block.ender.EnderCellBlockEntity;

public class EnderCellIntegration implements APGenericPeripheral {

    @Override
    public String getPeripheralType() {
        return "ender_cell";
    }

    // Note Powah's getEnergy is not thread safe because it will try to read/write HashMap each time somehow.
    @LuaFunction(mainThread = true)
    public final double getStoredEnergy(EnderCellBlockEntity blockEntity) {
        return blockEntity.getEnergy().getEnergyStored();
    }

    @LuaFunction(mainThread = true)
    public final double getMaxEnergy(EnderCellBlockEntity blockEntity) {
        return blockEntity.getEnergy().getMaxEnergyStored();
    }

    @LuaFunction
    public final int getChannel(EnderCellBlockEntity blockEntity) {
        return blockEntity.getChannel().get();
    }

    @LuaFunction(mainThread = true)
    public final void setChannel(EnderCellBlockEntity blockEntity, int channel) {
        blockEntity.getChannel().set(channel);
    }

    @LuaFunction
    public final int getMaxChannels(EnderCellBlockEntity blockEntity) {
        return blockEntity.getMaxChannels();
    }
}
