package de.srendi.advancedperipherals.gametest.oritech;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.impl.Peripherals;
import de.srendi.advancedperipherals.common.addons.oritech.ReactorIntegration;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import rearth.oritech.block.entity.reactor.NuclearReactorControllerBlockEntity;
import rearth.oritech.block.entity.reactor.ReactorFuelPortEntity;
import rearth.oritech.init.BlockContent;
import rearth.oritech.init.ItemContent;

import java.util.List;
import java.util.Map;

/**
 * Tests for the Oritech nuclear reactor integration.
 */
public final class OritechReactorTests {

    /**
     * A 3x3x3 reactor from (1, 1, 1) to (3, 3, 3): walls around a single rod in the middle, its fuel port on top of
     * it in the top wall and the controller in the north wall.
     */
    private static final BlockPos MIN = new BlockPos(1, 1, 1);
    private static final BlockPos ROD = MIN.offset(1, 1, 1);
    private static final BlockPos FUEL_PORT = MIN.offset(1, 2, 1);
    private static final BlockPos CONTROLLER = MIN.offset(1, 1, 0);

    // The fuel a small uranium pellet gives, from its reactor recipe
    private static final int PELLET_FUEL = 400;

    private static final ReactorIntegration REACTOR = new ReactorIntegration();

    private OritechReactorTests() {
    }

    public static void register() {
        TestRegistry.add("oritech_reactor_not_formed", 40, OritechReactorTests::notFormed);
        TestRegistry.add("oritech_reactor_reports_state", 100, OritechReactorTests::reportsState);
    }

    /**
     * A controller without a reactor around it reports that and no components, instead of failing.
     */
    private static void notFormed(GameTestHelper helper) {
        helper.setBlock(CONTROLLER, BlockContent.NUCLEAR_REACTOR_CONTROLLER.get());
        NuclearReactorControllerBlockEntity reactor = controller(helper);
        assertIsReactorPeripheral(helper);

        helper.assertFalse(REACTOR.isFormed(reactor), "isFormed() of a controller without reactor");
        helper.assertValueEqual(REACTOR.getHeat(reactor), 0, "getHeat() of a controller without reactor");
        helper.assertValueEqual(REACTOR.getActiveRods(reactor), 0, "getActiveRods() of a controller without reactor");
        helper.assertTrue(REACTOR.getComponents(reactor).isEmpty(), "getComponents() of a controller without reactor");
        helper.succeed();
    }

    /**
     * A running reactor reports its heat, energy, rods and the fuel of every rod, and the warning threshold can be
     * changed.
     */
    private static void reportsState(GameTestHelper helper) {
        buildReactor(helper);
        insertFuel(helper, 2);
        NuclearReactorControllerBlockEntity reactor = controller(helper);
        // What a player using the controller does
        reactor.init(null);
        helper.assertTrue(REACTOR.isFormed(reactor), "isFormed() after the reactor was built");
        assertIsReactorPeripheral(helper);

        helper.startSequence()
            .thenWaitUntil(() -> {
                helper.assertValueEqual(REACTOR.getActiveRods(reactor), 1, "getActiveRods()");
                helper.assertTrue(REACTOR.getHeat(reactor) > 0, "getHeat() should rise while the rod runs, was " + REACTOR.getHeat(reactor));
                helper.assertTrue(REACTOR.getEnergy(reactor) > 0, "getEnergy() should rise while the rod runs");
                helper.assertTrue(REACTOR.getHeat(reactor) < REACTOR.getMaxHeat(reactor), "getHeat() should be below getMaxHeat()");

                List<Map<String, Object>> components = REACTOR.getComponents(reactor);
                helper.assertValueEqual(components.size(), 1, "number of components");
                Map<String, Object> rod = components.getFirst();
                helper.assertValueEqual(rod.get("block"), "oritech:reactor_rod", "block of the component");
                helper.assertValueEqual(rod.get("x"), 0, "x of the rod");
                helper.assertValueEqual(rod.get("z"), 0, "z of the rod");
                helper.assertValueEqual(rod.get("heat"), REACTOR.getHeat(reactor), "heat of the only component");
                helper.assertValueEqual(rod.get("fuelCapacity"), PELLET_FUEL, "fuelCapacity of the rod");
                int fuel = (Integer) rod.get("fuel");
                helper.assertTrue(fuel > 0 && fuel < PELLET_FUEL, "the rod should burn its fuel, fuel was " + fuel);
            })
            .thenExecute(() -> {
                setWarningThreshold(helper, reactor, 123);
                helper.assertValueEqual(REACTOR.getWarningThreshold(reactor), 123, "getWarningThreshold() after setting it");
                helper.assertValueEqual(reactor.warningHeatThreshold, 123, "the threshold the reactor uses");
                try {
                    REACTOR.setWarningThreshold(reactor, -1);
                    throw helper.assertionException("setWarningThreshold(-1) should throw");
                } catch (LuaException expected) {
                    helper.assertValueEqual(REACTOR.getWarningThreshold(reactor), 123, "getWarningThreshold() after a rejected value");
                }
            })
            .thenSucceed();
    }

    private static void buildReactor(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(MIN, MIN.offset(2, 2, 2))) {
            Block block;
            if (pos.equals(ROD))
                block = BlockContent.REACTOR_ROD.get();
            else if (pos.equals(FUEL_PORT))
                block = BlockContent.REACTOR_FUEL_PORT.get();
            else if (pos.equals(CONTROLLER))
                block = BlockContent.NUCLEAR_REACTOR_CONTROLLER.get();
            else
                block = BlockContent.REACTOR_WALL.get();
            helper.setBlock(pos.immutable(), block);
        }
    }

    private static void insertFuel(GameTestHelper helper, int pellets) {
        ReactorFuelPortEntity port = helper.getBlockEntity(FUEL_PORT, ReactorFuelPortEntity.class);
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = port.getItemLookup(null).insert(ItemResource.of(ItemContent.SMALL_URANIUM_PELLET.get()), pellets, transaction);
            helper.assertValueEqual(inserted, pellets, "pellets inserted into the fuel port");
            transaction.commit();
        }
    }

    private static NuclearReactorControllerBlockEntity controller(GameTestHelper helper) {
        return helper.getBlockEntity(CONTROLLER, NuclearReactorControllerBlockEntity.class);
    }

    /**
     * Checks that a computer next to the controller sees it as an oritech_reactor peripheral, i.e. that the
     * integration is registered.
     */
    private static void assertIsReactorPeripheral(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(CONTROLLER);
        IPeripheral peripheral = Peripherals.getGenericPeripheral(helper.getLevel(), pos, Direction.NORTH, helper.getLevel().getBlockEntity(pos));
        helper.assertTrue(peripheral != null, "the controller is no peripheral, is the Oritech integration loaded?");
        boolean isReactor = "oritech_reactor".equals(peripheral.getType()) || peripheral.getAdditionalTypes().contains("oritech_reactor");
        helper.assertTrue(isReactor, "the controller should be an oritech_reactor peripheral, its type is " + peripheral.getType());
    }

    private static void setWarningThreshold(GameTestHelper helper, NuclearReactorControllerBlockEntity reactor, int threshold) {
        try {
            REACTOR.setWarningThreshold(reactor, threshold);
        } catch (LuaException e) {
            throw helper.assertionException("setWarningThreshold(" + threshold + ") threw " + e.getMessage());
        }
    }
}
