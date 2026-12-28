package de.srendi.advancedperipherals.gametest.powah;

import de.srendi.advancedperipherals.common.addons.powah.EnergyCellIntegration;
import de.srendi.advancedperipherals.common.addons.powah.SolarPanelIntegration;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import de.srendi.advancedperipherals.gametest.peripheral.IntegrationTests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import owmii.powah.block.energycell.EnergyCellBlockEntity;
import owmii.powah.block.solar.SolarBlockEntity;

/**
 * Tests for the Powah integration.
 */
public final class PowahTests {

    private static final BlockPos POS = new BlockPos(4, 1, 4);

    private PowahTests() {
    }

    public static void register() {
        TestRegistry.add("powah_energy_cell_reports_energy", 20, PowahTests::energyCell);
        TestRegistry.add("powah_solar_panel_reports_sky", 20, PowahTests::solarPanel);
    }

    /**
     * A computer sees an energy cell as an "energy_cell" peripheral that reports the energy in it.
     */
    private static void energyCell(GameTestHelper helper) {
        helper.setBlock(POS, block("energy_cell_basic"));
        EnergyCellBlockEntity cell = helper.getBlockEntity(POS, EnergyCellBlockEntity.class);
        IntegrationTests.assertType(helper, IntegrationTests.genericPeripheral(helper, POS), "energy_cell");

        EnergyCellIntegration integration = new EnergyCellIntegration();
        helper.assertValueEqual(integration.getStoredEnergy(cell), 0.0, "getStoredEnergy() of an empty cell");

        int[] inserted = new int[1];
        helper.startSequence()
            // Powah sets the capacity of a cell up on its first tick
            .thenWaitUntil(() -> helper.assertTrue(integration.getMaxEnergy(cell) > 0, "getMaxEnergy() should be the capacity of the cell"))
            .thenExecute(() -> {
                EnergyHandler energy = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(POS), Direction.NORTH);
                helper.assertTrue(energy != null, "the energy cell should take energy");
                try (Transaction transaction = Transaction.openRoot()) {
                    inserted[0] = energy.insert(500, transaction);
                    transaction.commit();
                }
                helper.assertTrue(inserted[0] > 0, "the energy cell should accept energy");
            })
            .thenWaitUntil(() -> helper.assertValueEqual(integration.getStoredEnergy(cell), (double) inserted[0], "getStoredEnergy() after inserting energy"))
            .thenSucceed();
    }

    /**
     * A computer sees a solar panel as a "solar_panel" peripheral that reports whether it sees the sky.
     */
    private static void solarPanel(GameTestHelper helper) {
        helper.setBlock(POS, block("solar_panel_basic"));
        SolarBlockEntity panel = helper.getBlockEntity(POS, SolarBlockEntity.class);
        IntegrationTests.assertType(helper, IntegrationTests.genericPeripheral(helper, POS), "solar_panel");
        SolarPanelIntegration integration = new SolarPanelIntegration();

        helper.setBlock(POS.above(), net.minecraft.world.level.block.Blocks.STONE);
        helper.succeedWhen(() -> helper.assertFalse(integration.canSeeSky(panel), "canSeeSky() under a block"));
    }

    private static net.minecraft.world.level.block.Block block(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("powah", id));
    }
}
