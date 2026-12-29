package de.srendi.advancedperipherals.common.blocks.blockentities;

import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.EnergyDetectorPeripheral;
import de.srendi.advancedperipherals.common.blocks.base.BaseDetectorEntity;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.setup.APBlockEntityTypes;
import de.srendi.advancedperipherals.common.util.proxy.EnergyStorageProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import net.neoforged.neoforge.transfer.energy.EmptyEnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

public class EnergyDetectorEntity extends BaseDetectorEntity<EnergyHandler, EnergyStorageProxy, EnergyDetectorPeripheral> {

    private static final EnergyHandler ZERO_STORAGE = EmptyEnergyHandler.INSTANCE;

    public EnergyDetectorEntity(BlockPos pos, BlockState state) {
        super(APBlockEntityTypes.ENERGY_DETECTOR.get(), pos, state, Capabilities.Energy.BLOCK);
    }

    @Override
    @NotNull
    protected EnergyDetectorPeripheral buildPeripheral() {
        return new EnergyDetectorPeripheral(this);
    }

    @Override
    @NotNull
    protected EnergyStorageProxy createProxy() {
        return new EnergyStorageProxy(this, APConfig.PERIPHERALS_CONFIG.energyDetectorMaxFlow.get());
    }

    @Override
    @NotNull
    protected EnergyHandler getZeroStorage() {
        return ZERO_STORAGE;
    }

    public static class Type<T extends EnergyDetectorEntity> extends BaseDetectorEntity.Type<T, EnergyHandler> {
        public Type(BlockEntitySupplier<? extends T> factory, Set<Block> validBlocks) {
            super(factory, validBlocks, Capabilities.Energy.BLOCK);
        }
    }
}
