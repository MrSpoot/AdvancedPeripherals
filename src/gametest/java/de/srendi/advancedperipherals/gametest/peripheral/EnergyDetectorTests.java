package de.srendi.advancedperipherals.gametest.peripheral;

import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.EnergyDetectorPeripheral;
import de.srendi.advancedperipherals.common.blocks.blockentities.EnergyDetectorEntity;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Tests for the energy detector. Vanilla has no energy blocks, so the energy goes into a Powah energy cell.
 */
public final class EnergyDetectorTests {

    private static final BlockPos DETECTOR = new BlockPos(2, 1, 2);
    // The detector takes energy in from the side it faces (north by default) and passes it out of the opposite side
    private static final BlockPos CELL = DETECTOR.south();
    private static final int SENT_PER_TICK = 100;
    private static final long LIMIT = 40;

    private EnergyDetectorTests() {
    }

    public static void register() {
        TestRegistry.add("energy_detector_limits_and_measures", 60, EnergyDetectorTests::limitsAndMeasures);
    }

    /**
     * The detector passes energy on up to its limit, reports how much went through, and keeps the limit a computer
     * set after the world was saved and loaded.
     */
    private static void limitsAndMeasures(GameTestHelper helper) {
        helper.setBlock(DETECTOR, APBlocks.ENERGY_DETECTOR.get());
        helper.setBlock(CELL, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("powah", "energy_cell_basic")));
        EnergyDetectorPeripheral detector = (EnergyDetectorPeripheral) helper.getBlockEntity(DETECTOR, EnergyDetectorEntity.class).getPeripheral();

        detector.setTransferRateLimit(LIMIT);
        helper.assertValueEqual(detector.getTransferRateLimit(), LIMIT, "getTransferRateLimit() after setting it");

        long[] accepted = new long[1];
        helper.onEachTick(() -> accepted[0] = send(helper, SENT_PER_TICK));
        helper.startSequence()
            .thenWaitUntil(() -> {
                helper.assertValueEqual(accepted[0], LIMIT, "energy the detector accepts in a tick");
                helper.assertValueEqual(detector.getTransferRate(), LIMIT, "getTransferRate()");
            })
            .thenExecute(() -> {
                EnergyDetectorEntity reloaded = (EnergyDetectorEntity) Persistence.reload(helper, DETECTOR);
                helper.assertValueEqual(reloaded.getTransferRateLimit(), LIMIT, "transfer rate limit after a save and load");
            })
            .thenSucceed();
    }

    private static int send(GameTestHelper helper, int amount) {
        EnergyHandler input = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(DETECTOR), Direction.NORTH);
        if (input == null)
            throw helper.assertionException("The energy detector has no energy input on its front");
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = input.insert(amount, transaction);
            transaction.commit();
            return inserted;
        }
    }
}
