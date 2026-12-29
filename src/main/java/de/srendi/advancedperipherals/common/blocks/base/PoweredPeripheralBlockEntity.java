package de.srendi.advancedperipherals.common.blocks.base;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.lib.peripherals.BasePeripheral;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

public abstract class PoweredPeripheralBlockEntity<T extends BasePeripheral<?>> extends PeripheralBlockEntity<T> {

    private final SimpleEnergyHandler energyStorage;

    protected PoweredPeripheralBlockEntity(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
        this.energyStorage = APConfig.PERIPHERALS_CONFIG.enablePoweredPeripherals.get() ? new SimpleEnergyHandler(this.getMaxEnergyStored()) : null;
    }

    protected abstract int getMaxEnergyStored();

    @Override
    public void saveAdditional(@NotNull ValueOutput compound) {
        super.saveAdditional(compound);
        if (energyStorage != null)
            compound.putInt("energy", energyStorage.getAmountAsInt());
    }

    @Override
    public void loadAdditional(@NotNull ValueInput compound) {
        super.loadAdditional(compound);
        if (energyStorage != null)
            energyStorage.set(Math.min(compound.getIntOr("energy", 0), energyStorage.getCapacityAsInt()));
    }

    @Nullable
    public EnergyHandler createEnergyStorageCap(@Nullable Direction side) {
        return energyStorage;
    }

    public static class Type<T extends PoweredPeripheralBlockEntity<?>> extends PeripheralBlockEntity.Type<T> {
        public Type(BlockEntitySupplier<? extends T> factory, Set<Block> validBlocks) {
            super(factory, validBlocks);
        }

        @Override
        public void registerCapabilities(RegisterCapabilitiesEvent event) {
            super.registerCapabilities(event);
            event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                this,
                (be, side) -> be.createEnergyStorageCap(side)
            );
        }
    }
}
