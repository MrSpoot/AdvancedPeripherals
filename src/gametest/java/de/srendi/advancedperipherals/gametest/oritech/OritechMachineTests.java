package de.srendi.advancedperipherals.gametest.oritech;

import dan200.computercraft.api.lua.LuaException;
import de.srendi.advancedperipherals.common.addons.oritech.MachineIntegration;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import de.srendi.advancedperipherals.gametest.peripheral.IntegrationTests;
import de.srendi.advancedperipherals.gametest.peripheral.Persistence;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import rearth.oritech.block.base.entity.MachineBlockEntity;
import rearth.oritech.block.base.entity.UpgradableMachineBlockEntity;
import rearth.oritech.init.BlockContent;

import java.util.List;
import java.util.Map;

/**
 * Tests for the integration of the Oritech machines, with the pulverizer as the machine and a blaze rod as the recipe
 * (one rod gives three blaze powder).
 */
public final class OritechMachineTests {

    private static final BlockPos MACHINE = new BlockPos(2, 1, 2);
    private static final MachineIntegration INTEGRATION = new MachineIntegration();

    private OritechMachineTests() {
    }

    public static void register() {
        TestRegistry.add("oritech_machine_reports_recipe", 200, OritechMachineTests::reportsRecipe);
        TestRegistry.add("oritech_machine_can_be_turned_off", 200, OritechMachineTests::turnOff);
        TestRegistry.add("oritech_machine_reports_upgrades", 40, OritechMachineTests::upgrades);
    }

    /**
     * A working machine reports its recipe and progress, and a computer sees it as an oritech_machine peripheral.
     */
    private static void reportsRecipe(GameTestHelper helper) {
        MachineBlockEntity machine = pulverizer(helper);
        IntegrationTests.assertType(helper, IntegrationTests.genericPeripheral(helper, MACHINE), "oritech_machine");
        helper.assertTrue(INTEGRATION.isFormed(machine), "isFormed() of a pulverizer");
        helper.assertTrue(INTEGRATION.getRecipe(machine) == null, "getRecipe() of an empty machine should be nil");
        helper.assertFalse(INTEGRATION.isWorking(machine), "isWorking() of a machine that never worked");

        insert(helper, machine, Items.BLAZE_ROD, 4);
        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(INTEGRATION.isWorking(machine), "the machine should work on the blaze rods"))
            .thenExecute(() -> {
                Map<String, Object> recipe = INTEGRATION.getRecipe(machine);
                helper.assertTrue(recipe != null, "getRecipe() while working");
                helper.assertValueEqual(recipe.get("type"), "oritech:pulverizer", "type of the recipe");
                helper.assertValueEqual(recipe.get("inputs"), List.of(List.of("minecraft:blaze_rod")), "inputs of the recipe");
                helper.assertValueEqual(recipe.get("outputs"), List.of(Map.of("name", "minecraft:blaze_powder", "count", 3)), "outputs of the recipe");
                helper.assertTrue(((Number) recipe.get("time")).intValue() > 0, "time of the recipe should be positive, was " + recipe.get("time"));
                helper.assertTrue(INTEGRATION.getEnergyUsage(machine) > 0, "getEnergyUsage() of a working machine");
            })
            .thenWaitUntil(() -> {
                double progress = INTEGRATION.getProgress(machine);
                helper.assertTrue(progress > 0 && progress < 1, "getProgress() should be between 0 and 1 while crafting, was " + progress);
            })
            .thenWaitUntil(() -> helper.assertTrue(countOf(machine, Items.BLAZE_POWDER) >= 3, "the machine should finish a craft"))
            .thenSucceed();
    }

    /**
     * A machine turned off by a computer stops working and keeps its progress, stays off after a save and load and
     * works again when turned on.
     */
    private static void turnOff(GameTestHelper helper) {
        MachineBlockEntity machine = pulverizer(helper);
        helper.assertTrue(isEnabled(helper, machine), "a new machine should be on");
        insert(helper, machine, Items.BLAZE_ROD, 4);

        double[] progressWhenOff = new double[1];
        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(INTEGRATION.getProgress(machine) > 0, "the machine should start crafting"))
            .thenExecute(() -> {
                INTEGRATION.setEnabled(machine, false);
                helper.assertFalse(isEnabled(helper, machine), "isEnabled() after setEnabled(false)");
                progressWhenOff[0] = INTEGRATION.getProgress(machine);
            })
            .thenIdle(30)
            .thenExecute(() -> {
                helper.assertValueEqual(INTEGRATION.getProgress(machine), progressWhenOff[0], "progress of a machine that is off");
                helper.assertFalse(INTEGRATION.isWorking(machine), "isWorking() of a machine that is off");
                helper.assertValueEqual(countOf(machine, Items.BLAZE_POWDER), 0, "blaze powder made while off");

                MachineBlockEntity reloaded = (MachineBlockEntity) Persistence.reload(helper, MACHINE);
                helper.assertFalse(isEnabled(helper, reloaded), "the machine should still be off after a save and load");

                INTEGRATION.setEnabled(machine, true);
                helper.assertTrue(isEnabled(helper, machine), "isEnabled() after setEnabled(true)");
            })
            .thenWaitUntil(() -> helper.assertTrue(countOf(machine, Items.BLAZE_POWDER) >= 3, "the machine should work again when turned on"))
            .thenSucceed();
    }

    /**
     * Addons around a machine change its speed, and getUpgrades reports them.
     */
    private static void upgrades(GameTestHelper helper) {
        UpgradableMachineBlockEntity machine = (UpgradableMachineBlockEntity) pulverizer(helper);
        machine.initAddons();
        Map<String, Object> before = INTEGRATION.getUpgrades(machine);
        helper.assertValueEqual(before.get("addons"), 0, "addons of a machine without addons");
        helper.assertValueEqual(before.get("speed"), 1f, "speed of a machine without addons");
        // Oritech refills this list when it looks for addons again
        List<BlockPos> slots = List.copyOf(machine.getOpenAddonSlots());
        helper.assertTrue(!slots.isEmpty(), "a pulverizer should have slots for addons");

        // What happens when a player places an addon next to the machine
        helper.getLevel().setBlockAndUpdate(slots.getFirst(), BlockContent.MACHINE_SPEED_ADDON.get().defaultBlockState());
        machine.initAddons();

        Map<String, Object> after = INTEGRATION.getUpgrades(machine);
        helper.assertValueEqual(after.get("addons"), 1, "addons after placing a speed addon");
        helper.assertTrue((Float) after.get("speed") < 1f, "a speed addon should make recipes take less time, speed was " + after.get("speed"));
        helper.assertValueEqual(after.get("openSlots"), slots.size() - 1, "open slots after placing an addon");
        helper.succeed();
    }

    private static MachineBlockEntity pulverizer(GameTestHelper helper) {
        helper.setBlock(MACHINE, BlockContent.PULVERIZER.get());
        MachineBlockEntity machine = helper.getBlockEntity(MACHINE, MachineBlockEntity.class);
        machine.energyStorage.set(machine.energyStorage.getCapacityAsLong());
        return machine;
    }

    private static void insert(GameTestHelper helper, MachineBlockEntity machine, Item item, int count) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = machine.inventory.insert(ItemResource.of(item), count, transaction);
            helper.assertValueEqual(inserted, count, "items inserted into the machine");
            transaction.commit();
        }
    }

    private static int countOf(MachineBlockEntity machine, Item item) {
        int count = 0;
        for (int slot = 0; slot < machine.inventory.size(); slot++) {
            if (machine.inventory.getResource(slot).is(item))
                count += machine.inventory.getAmountAsInt(slot);
        }
        return count;
    }

    private static boolean isEnabled(GameTestHelper helper, MachineBlockEntity machine) {
        try {
            return INTEGRATION.isEnabled(machine);
        } catch (LuaException e) {
            throw helper.assertionException("isEnabled() threw " + e.getMessage());
        }
    }
}
