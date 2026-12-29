package de.srendi.advancedperipherals.common.util.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * Looks up the transfer capabilities and wraps them into the simulate based handlers our peripherals work with.
 */
public final class CapabilityUtil {
    private CapabilityUtil() {}

    @Nullable
    public static IItemHandler wrapItems(@Nullable ResourceHandler<ItemResource> handler) {
        return handler == null ? null : IItemHandler.of(handler);
    }

    @Nullable
    public static IFluidHandler wrapFluids(@Nullable ResourceHandler<FluidResource> handler) {
        return handler == null ? null : IFluidHandler.of(handler);
    }

    @Nullable
    public static IEnergyStorage wrapEnergy(@Nullable EnergyHandler handler) {
        return handler == null ? null : IEnergyStorage.of(handler);
    }

    @Nullable
    public static IItemHandler getItemHandler(Level level, BlockPos pos, @Nullable Direction side) {
        return wrapItems(level.getCapability(Capabilities.Item.BLOCK, pos, side));
    }

    @Nullable
    public static IFluidHandler getFluidHandler(Level level, BlockPos pos, @Nullable Direction side) {
        return wrapFluids(level.getCapability(Capabilities.Fluid.BLOCK, pos, side));
    }

    @Nullable
    public static IEnergyStorage getEnergyStorage(Level level, BlockPos pos, @Nullable Direction side) {
        return wrapEnergy(level.getCapability(Capabilities.Energy.BLOCK, pos, side));
    }
}
