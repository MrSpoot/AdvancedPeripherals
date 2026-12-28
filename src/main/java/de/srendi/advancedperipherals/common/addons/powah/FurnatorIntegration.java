package de.srendi.advancedperipherals.common.addons.powah;

import owmii.powah.block.furnator.FurnatorBlockEntity;
import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.common.util.LuaConverter;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;

public class FurnatorIntegration implements APGenericPeripheral {

    @Override
    public String getPeripheralType() {
        return "furnator";
    }

    @LuaFunction
    public final boolean isBurning(FurnatorBlockEntity blockEntity) {
        return blockEntity.isBurning();
    }

    @LuaFunction(mainThread = true)
    public final double getStoredEnergy(FurnatorBlockEntity blockEntity) {
        return blockEntity.getEnergy().getEnergyStored();
    }

    @LuaFunction(mainThread = true)
    public final double getMaxEnergy(FurnatorBlockEntity blockEntity) {
        return blockEntity.getEnergy().getMaxEnergyStored();
    }

    @LuaFunction(mainThread = true)
    public final double getCarbon(FurnatorBlockEntity blockEntity) {
        // Technically getCarbon is thread safe, but perCent is not atomic
        return blockEntity.getCarbon().perCent();
    }

    @LuaFunction(mainThread = true)
    public final Object getFuelSlot(FurnatorBlockEntity blockEntity) {
        return LuaConverter.itemStackToLua(blockEntity.getInventory().getStackInSlot(1));
    }
}
