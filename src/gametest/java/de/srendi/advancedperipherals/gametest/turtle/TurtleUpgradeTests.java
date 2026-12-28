package de.srendi.advancedperipherals.gametest.turtle;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.ObjectArguments;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.BlockReaderPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.ChatBoxPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.CompassPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.EnvironmentDetectorPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.GeoScannerPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.PlayerDetectorPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.SaddlePeripheral;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestLuaContext;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * Tests for the turtle upgrades. Every test puts a real turtle with the upgrade on its left side, turns it on and
 * checks what the upgrade's peripheral does.
 */
public final class TurtleUpgradeTests {

    private static final BlockPos TURTLE = new BlockPos(4, 1, 4);
    // Turtles face north when placed without a player
    private static final BlockPos IN_FRONT = TURTLE.north();

    private TurtleUpgradeTests() {
    }

    public static void register() {
        add("compass_turtle", "compass", (helper, turtle) -> {
            CompassPeripheral compass = (CompassPeripheral) peripheral(turtle);
            helper.assertValueEqual(compass.getFacing(), "north", "getFacing() of a turtle facing north");
        });
        add("environment_turtle", "environment_detector", (helper, turtle) -> {
            EnvironmentDetectorPeripheral detector = (EnvironmentDetectorPeripheral) peripheral(turtle);
            helper.assertValueEqual(detector.getDimension(), "minecraft:overworld", "getDimension()");
        });
        add("geoscanner_turtle", "geo_scanner", (helper, turtle) -> {
            helper.setBlock(TURTLE.east(), Blocks.DIAMOND_ORE);
            GeoScannerPeripheral scanner = (GeoScannerPeripheral) peripheral(turtle);
            List<Object> blocks = LuaResults.list(helper, "scanBlocks", call(helper, () -> scanner.scanBlocks(new ObjectArguments(1))));
            boolean found = blocks.stream().anyMatch(block -> "minecraft:diamond_ore".equals(LuaResults.table(helper, "scanBlocks", block).get("name")));
            helper.assertTrue(found, "scanBlocks(1) should find the ore next to the turtle");
        });
        add("player_turtle", "player_detector", (helper, turtle) -> {
            PlayerDetectorPeripheral detector = (PlayerDetectorPeripheral) peripheral(turtle);
            helper.assertTrue(detector.getOnlinePlayers() != null, "getOnlinePlayers()");
            helper.assertTrue(detector.getPlayersInRange(10).isEmpty(), "getPlayersInRange(10) without players");
        });
        add("chatty_turtle", "chat_box", (helper, turtle) -> {
            ChatBoxPeripheral chatBox = (ChatBoxPeripheral) peripheral(turtle);
            helper.assertValueEqual(LuaResults.value(helper, "sendMessage", call(helper, () -> chatBox.sendMessage("hello from a turtle", Optional.empty()))), true, "sendMessage()");
        });
        add("chunky_turtle", "chunky", (helper, turtle) -> {
            ChunkPos chunk = ChunkPos.containing(helper.absolutePos(TURTLE));
            TicketStorage tickets = helper.getLevel().getDataStorage().computeIfAbsent(TicketStorage.TYPE);
            // The test server forces the chunks of the tests with the vanilla ticket type
            boolean forced = tickets.getTickets(chunk.pack()).stream().anyMatch(ticket -> !ticket.getType().hasTimeout() && ticket.getType() != TicketType.FORCED);
            helper.assertTrue(forced, "the chunk of the chunky turtle should be force loaded");
        });
        add("weak_automata", "weak_automata", (helper, turtle) -> {
            helper.setBlock(IN_FRONT, Blocks.STONE);
            turtle.getInventory().setItem(0, new ItemStack(Items.DIAMOND_PICKAXE));
            turtle.setFuelLevel(1000);
            Object dug = callByName(helper, peripheral(turtle), "digBlock").getResult()[0];
            helper.assertValueEqual(dug, true, "digBlock()");
            helper.assertBlockPresent(Blocks.AIR, IN_FRONT);
        });
        add("block_reader_turtle", "block_reader", (helper, turtle) -> {
            helper.setBlock(IN_FRONT, Blocks.STONE);
            helper.assertValueEqual(((BlockReaderPeripheral) peripheral(turtle)).getBlockName(), "minecraft:stone", "getBlockName()");
        });
        TestRegistry.add("turtle_saddle_captures", 100, TurtleUpgradeTests::saddle);
        TestRegistry.add("turtle_warp_blocked_target", 100, TurtleUpgradeTests::warpBlockedTarget);
        for (String core : List.of("husbandry_automata", "end_automata", "overpowered_weak_automata", "overpowered_husbandry_automata", "overpowered_end_automata"))
            add(core, core, (helper, turtle) -> {
            });
    }

    /**
     * A saddle turtle picks up the animal in front of it and lets it go again.
     */
    private static void saddle(GameTestHelper helper) {
        ITurtleAccess turtle = placeTurtle(helper, "saddle_turtle");
        Mob pig = helper.spawnWithNoFreeWill(EntityType.PIG, IN_FRONT);

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(turtle.getPeripheral(TurtleSide.LEFT) != null, "the turtle should have a peripheral on the left once it is on"))
            .thenExecute(() -> {
                SaddlePeripheral saddle = (SaddlePeripheral) peripheral(turtle);
                turtle.setFuelLevel(1000);
                helper.assertValueEqual(LuaResults.value(helper, "capture", call(helper, saddle::capture)), true, "capture()");
            })
            .thenIdle(10)
            .thenExecute(() -> {
                SaddlePeripheral saddle = (SaddlePeripheral) peripheral(turtle);
                helper.assertTrue(saddle.hasRider() && pig.isPassenger(), "the pig should sit on the turtle");
                helper.assertValueEqual(LuaResults.value(helper, "release", saddle.release()), true, "release()");
                helper.assertFalse(saddle.hasRider() || pig.isPassenger(), "the pig should be released");
            })
            .thenSucceed();
    }

    /**
     * A turtle does not warp into a block, which would destroy it, and does not pay for the attempt. Water is a
     * free target.
     */
    private static void warpBlockedTarget(GameTestHelper helper) {
        ITurtleAccess turtle = placeTurtle(helper, "end_automata");
        BlockPos away = TURTLE.east(3);
        BlockPos home = helper.absolutePos(TURTLE);

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(turtle.getPeripheral(TurtleSide.LEFT) != null, "the turtle should have a peripheral on the left once it is on"))
            .thenExecute(() -> {
                turtle.setFuelLevel(1000);
                LuaResults.value(helper, "savePoint", callByName(helper, peripheral(turtle), "savePoint", "home"));
                helper.assertTrue(turtle.teleportTo(helper.getLevel(), helper.absolutePos(away)), "the turtle should move away");

                for (Block blocked : List.of(Blocks.STONE, Blocks.CHEST)) {
                    helper.setBlock(TURTLE, blocked);
                    Object[] result = callByName(helper, peripheral(turtle), "warpToPoint", "home").getResult();
                    helper.assertValueEqual(result[result.length - 1], "Move forbidden", "result of warpToPoint() into " + blocked);
                    helper.assertBlockPresent(blocked, TURTLE);
                    helper.assertValueEqual(turtle.getPosition(), helper.absolutePos(away), "position after the refused warp");
                    helper.assertValueEqual(turtle.getFuelLevel(), 1000, "fuel after the refused warp");
                }

                helper.setBlock(TURTLE, Blocks.WATER);
                helper.assertValueEqual(LuaResults.value(helper, "warpToPoint", callByName(helper, peripheral(turtle), "warpToPoint", "home")), true, "warpToPoint() into water");
                helper.assertValueEqual(turtle.getPosition(), home, "position after the warp");
            })
            .thenSucceed();
    }

    /**
     * Adds a test that the upgrade gives the turtle a peripheral of the given type, followed by the check.
     */
    private static void add(String upgrade, String type, BiConsumer<GameTestHelper, ITurtleAccess> check) {
        TestRegistry.add("turtle_upgrade_" + upgrade, 100, helper -> {
            ITurtleAccess turtle = placeTurtle(helper, upgrade);
            helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(turtle.getPeripheral(TurtleSide.LEFT) != null, "the turtle should have a peripheral on the left once it is on"))
                .thenExecute(() -> helper.assertValueEqual(peripheral(turtle).getType(), type, "type of the " + upgrade + " peripheral"))
                // Some upgrades only act on their next tick (the chunky turtle loads its chunk then), so the check is
                // repeated until it passes
                .thenWaitUntil(() -> check.accept(helper, turtle))
                .thenSucceed();
        });
    }

    private static ITurtleAccess placeTurtle(GameTestHelper helper, String upgrade) {
        helper.setBlock(TURTLE, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("computercraft", "turtle_normal")));
        TurtleBlockEntity turtle = helper.getBlockEntity(TURTLE, TurtleBlockEntity.class);
        ResourceKey<ITurtleUpgrade> key = ITurtleUpgrade.createKey(Identifier.fromNamespaceAndPath("advancedperipherals", upgrade));
        Holder.Reference<ITurtleUpgrade> holder = helper.getLevel().registryAccess().lookupOrThrow(ITurtleUpgrade.REGISTRY).getOrThrow(key);
        turtle.getAccess().setUpgrade(TurtleSide.LEFT, UpgradeData.ofDefault(holder));
        turtle.createServerComputer().turnOn();
        return turtle.getAccess();
    }

    private static IPeripheral peripheral(ITurtleAccess turtle) {
        return turtle.getPeripheral(TurtleSide.LEFT);
    }

    /**
     * Calls a peripheral method by its Lua name, the way a computer does. Needed for the methods the automata cores
     * get from their plugins.
     */
    private static MethodResult callByName(GameTestHelper helper, IPeripheral peripheral, String method, Object... arguments) {
        if (!(peripheral instanceof dan200.computercraft.api.peripheral.IDynamicPeripheral dynamic))
            throw helper.assertionException(peripheral.getType() + " has no methods to call by name");
        int index = Arrays.asList(dynamic.getMethodNames()).indexOf(method);
        helper.assertTrue(index >= 0, peripheral.getType() + " should have the method " + method + ", has " + Arrays.toString(dynamic.getMethodNames()));
        return call(helper, () -> dynamic.callMethod(new TestComputer(), TestLuaContext.INSTANCE, index, new ObjectArguments(arguments)));
    }

    private static MethodResult call(GameTestHelper helper, LuaCall call) {
        try {
            return call.run();
        } catch (LuaException e) {
            throw helper.assertionException("The peripheral threw a LuaException: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface LuaCall {
        MethodResult run() throws LuaException;
    }
}
