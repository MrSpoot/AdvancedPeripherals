package de.srendi.advancedperipherals.common.blocks.blockentities;

import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.FluidDetectorPeripheral;
import de.srendi.advancedperipherals.common.blocks.base.BaseDetectorEntity;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.setup.APBlockEntityTypes;
import de.srendi.advancedperipherals.common.util.proxy.FluidStorageProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.NotNull;
import java.util.Set;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

public class FluidDetectorEntity extends BaseDetectorEntity<ResourceHandler<FluidResource>, FluidStorageProxy, FluidDetectorPeripheral> {

    private static final ResourceHandler<FluidResource> ZERO_STORAGE = new FluidStacksResourceHandler(1, 0);

    public FluidDetectorEntity(BlockPos pos, BlockState state) {
        super(APBlockEntityTypes.FLUID_DETECTOR.get(), pos, state, Capabilities.Fluid.BLOCK);
    }

    @Override
    @NotNull
    protected FluidDetectorPeripheral buildPeripheral() {
        return new FluidDetectorPeripheral(this);
    }

    @Override
    @NotNull
    protected FluidStorageProxy createProxy() {
        return new FluidStorageProxy(this, APConfig.PERIPHERALS_CONFIG.fluidDetectorMaxFlow.get());
    }

    @Override
    @NotNull
    protected ResourceHandler<FluidResource> getZeroStorage() {
        return ZERO_STORAGE;
    }

    public static class Type<T extends FluidDetectorEntity> extends BaseDetectorEntity.Type<T, ResourceHandler<FluidResource>> {
        public Type(BlockEntitySupplier<? extends T> factory, Set<Block> validBlocks) {
            super(factory, validBlocks, Capabilities.Fluid.BLOCK);
        }
    }
}
