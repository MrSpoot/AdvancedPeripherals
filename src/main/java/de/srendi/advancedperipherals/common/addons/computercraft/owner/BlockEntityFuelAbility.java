package de.srendi.advancedperipherals.common.addons.computercraft.owner;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.lib.peripherals.IPeripheralBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

public class BlockEntityFuelAbility<T extends BlockEntity & IPeripheralBlockEntity> extends FuelAbility<BlockEntityPeripheralOwner<T>> {

    public BlockEntityFuelAbility(@NotNull BlockEntityPeripheralOwner<T> owner) {
        super(owner);
    }

    @Override
    protected boolean consumeFuel(int count) {
        EnergyHandler energyStorage = getEnergyHandler();
        if (energyStorage != null) {
            int energyCount = count * APConfig.METAPHYSICS_CONFIG.energyToFuelRate.get();
            try (Transaction transaction = Transaction.openRoot()) {
                if (energyStorage.extract(energyCount, transaction) == energyCount) {
                    transaction.commit();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected int getMaxFuelConsumptionRate() {
        return FuelAbility.MIN_FUEL_CONSUMING_RATE;
    }

    @Override
    public boolean isFuelConsumptionDisabled() {
        return !APConfig.PERIPHERALS_CONFIG.enablePoweredPeripherals.get();
    }

    @Override
    public int getFuelCount() {
        EnergyHandler energyStorage = getEnergyHandler();
        if (energyStorage != null)
            return energyStorage.getAmountAsInt() / APConfig.METAPHYSICS_CONFIG.energyToFuelRate.get();
        return 0;
    }

    @Override
    public int getFuelMaxCount() {
        EnergyHandler energyStorage = getEnergyHandler();
        if (energyStorage != null)
            return energyStorage.getCapacityAsInt() / APConfig.METAPHYSICS_CONFIG.energyToFuelRate.get();
        return 0;
    }

    @Override
    public void addFuel(int count) {
        EnergyHandler energyStorage = getEnergyHandler();
        if (energyStorage != null) {
            try (Transaction transaction = Transaction.openRoot()) {
                energyStorage.insert(count * APConfig.METAPHYSICS_CONFIG.energyToFuelRate.get(), transaction);
                transaction.commit();
            }
        }
    }

    private EnergyHandler getEnergyHandler() {
        return owner.getLevel().getCapability(Capabilities.Energy.BLOCK, owner.getPos(), null);
    }
}
