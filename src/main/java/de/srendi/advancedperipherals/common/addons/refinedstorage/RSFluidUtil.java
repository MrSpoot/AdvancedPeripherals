package de.srendi.advancedperipherals.common.addons.refinedstorage;

import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.neoforge.support.resource.VariantUtil;
import net.neoforged.neoforge.fluids.FluidStack;

public final class RSFluidUtil {
    private RSFluidUtil() {
    }

    public static FluidStack toFluidStack(FluidResource resource, long amount) {
        return VariantUtil.toPlatform(resource).toStack((int) Math.min(amount, Integer.MAX_VALUE));
    }

    public static FluidResource ofFluidStack(FluidStack stack) {
        return VariantUtil.ofPlatform(net.neoforged.neoforge.transfer.fluid.FluidResource.of(stack));
    }
}
