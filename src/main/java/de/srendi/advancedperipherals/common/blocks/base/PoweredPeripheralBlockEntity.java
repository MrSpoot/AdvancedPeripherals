package de.srendi.advancedperipherals.common.blocks.base;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.lib.peripherals.BasePeripheral;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public abstract class PoweredPeripheralBlockEntity<T extends BasePeripheral<?>> extends PeripheralBlockEntity<T> {

    @Nullable
    private final SimpleEnergyHandler energyStorage;

    protected PoweredPeripheralBlockEntity(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
        this.energyStorage = APConfig.PERIPHERALS_CONFIG.enablePoweredPeripherals.get() ? new SimpleEnergyHandler(this.getMaxEnergyStored()) {
            @Override
            protected void onEnergyChanged(int previousAmount) {
                setChanged();
            }
        } : null;
    }

    protected abstract int getMaxEnergyStored();

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        if (energyStorage != null)
            energyStorage.serialize(output);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        if (energyStorage != null)
            energyStorage.deserialize(input);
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
