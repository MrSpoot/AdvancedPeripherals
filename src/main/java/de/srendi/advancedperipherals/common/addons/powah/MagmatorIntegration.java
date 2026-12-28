package de.srendi.advancedperipherals.common.addons.powah;

import owmii.powah.block.magmator.MagmatorBlockEntity;
import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.common.util.LuaConverter;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;

public class MagmatorIntegration implements APGenericPeripheral {

    @Override
    public String getPeripheralType() {
        return "magmator";
    }

    @LuaFunction(mainThread = true)
    public final double getStoredEnergy(MagmatorBlockEntity blockEntity) {
        return blockEntity.getEnergy().getEnergyStored();
    }

    @LuaFunction(mainThread = true)
    public final double getMaxEnergy(MagmatorBlockEntity blockEntity) {
        return blockEntity.getEnergy().getMaxEnergyStored();
    }

    @LuaFunction
    public final boolean isBurning(MagmatorBlockEntity blockEntity) {
        return blockEntity.isBurning();
    }

    // getTank is thread safe
    @LuaFunction
    public final Object getFuelTank(MagmatorBlockEntity blockEntity) {
        return LuaConverter.fluidStackToLua(blockEntity.getTank().getFluid());
    }
}
