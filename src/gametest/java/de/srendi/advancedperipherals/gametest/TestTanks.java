package de.srendi.advancedperipherals.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * AE2 sky stone tanks, used as fluid targets. The bridges only reach blocks with a block entity, so cauldrons don't work.
 */
public final class TestTanks {

    private TestTanks() {
    }

    public static void place(GameTestHelper helper, BlockPos pos, Fluid fluid, int amount) {
        helper.setBlock(pos, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("ae2", "sky_stone_tank")));
        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertValueEqual(handler(helper, pos).insert(FluidResource.of(fluid), amount, transaction), amount, "fluid put into the tank");
            transaction.commit();
        }
    }

    public static long amount(GameTestHelper helper, BlockPos pos) {
        return handler(helper, pos).getAmountAsLong(0);
    }

    private static ResourceHandler<FluidResource> handler(GameTestHelper helper, BlockPos pos) {
        return helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(pos), null);
    }
}
