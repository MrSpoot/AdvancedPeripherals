package de.srendi.advancedperipherals.gametest.ae2;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.parts.PartHelper;
import appeng.api.stacks.AEFluidKey;
import appeng.api.util.AEColor;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.me.service.P2PService;
import appeng.util.SettingsFrom;
import appeng.me.cells.BasicCellHandler;
import appeng.me.cells.BasicCellInventory;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.ObjectArguments;
import dan200.computercraft.api.filesystem.WritableMount;
import dan200.computercraft.api.network.wired.WiredElement;
import dan200.computercraft.api.network.wired.WiredElementCapability;
import dan200.computercraft.impl.network.wired.WiredNodeImpl;
import dan200.computercraft.shared.ModRegistry;
import dan200.computercraft.shared.peripheral.modem.wired.CableBlock;
import de.srendi.advancedperipherals.common.addons.ae2.AE2Registries;
import de.srendi.advancedperipherals.common.addons.ae2.WiredCableP2PTunnelPart;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.FluidDetectorPeripheral;
import de.srendi.advancedperipherals.common.blocks.blockentities.FluidDetectorEntity;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.MEBridgePeripheral;
import de.srendi.advancedperipherals.common.blocks.blockentities.MEBridgeEntity;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.util.StatusConstants;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import de.srendi.advancedperipherals.gametest.TestTanks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ME Bridge tests that only need AE2.
 */
public final class MEBridgeTests {

    private MEBridgeTests() {
    }

    public static void register() {
        TestRegistry.add("me_bridge_not_connected_before_boot", 40, MEBridgeTests::notConnectedBeforeBoot);
        TestRegistry.add("me_bridge_reads_storage", 100, MEBridgeTests::readsStorage);
        TestRegistry.add("me_bridge_moves_items", 100, MEBridgeTests::movesItems);
        TestRegistry.add("me_bridge_moves_fluids", 100, MEBridgeTests::movesFluids);
        TestRegistry.add("me_bridge_measures_external_storage", 100, MEBridgeTests::externalStorage);
        TestRegistry.add("me_bridge_mounts_disk_cell", 100, MEBridgeTests::mountsDiskCell);
        TestRegistry.add("cable_p2p_connects_wired_networks", 100, MEBridgeTests::cableTunnel);
        TestRegistry.add("fluid_detector_limits_and_measures", 40, MEBridgeTests::fluidDetector);
        TestRegistry.add("me_bridge_crafts_item", 200, MEBridgeTests::craftsItem);
    }

    /**
     * A computer can see the ME Bridge before its grid node exists, for example right after it was placed or when the
     * chunk loads. Calls in that moment must report that the bridge is not connected instead of throwing. Without
     * energy the bridge must report that it is not online.
     */
    private static void notConnectedBeforeBoot(GameTestHelper helper) {
        helper.setBlock(AENetworkFixture.BRIDGE, APBlocks.ME_BRIDGE.get());
        MEBridgePeripheral bridge = helper.getBlockEntity(AENetworkFixture.BRIDGE, MEBridgeEntity.class).getPeripheral();
        helper.assertTrue(bridge != null, "The ME Bridge has no peripheral, is it disabled in the config?");

        helper.assertFalse(bridge.isConnected(), "isConnected() before the bridge ticked");
        Object[] result = bridge.getMaxItemStorage().getResult();
        helper.assertValueEqual(result[1], StatusConstants.NOT_CONNECTED.toString(), "error of getMaxItemStorage() before the bridge ticked");

        // Without energy the network still forms ("connected"), but it is not powered, which isOnline() reports
        helper.runAfterDelay(20, () -> {
            helper.assertValueEqual(bridge.isOnline(), false, "isOnline() without energy");
            helper.succeed();
        });
    }

    /**
     * Items move between the network and a chest, from and to given slots. Nothing is lost if the target slot is taken
     * or does not exist.
     */
    private static void movesItems(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        BlockPos chestPos = AENetworkFixture.BRIDGE.east();
        helper.setBlock(chestPos, net.minecraft.world.level.block.Blocks.CHEST);
        ChestBlockEntity chest = helper.getBlockEntity(chestPos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        chest.setItem(1, new ItemStack(Items.COBBLESTONE, 64));
        TestComputer computer = new TestComputer();

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenExecute(() -> {
                MEBridgePeripheral bridge = network.bridge();
                helper.assertValueEqual(moved(helper, "importItem", () -> bridge.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:cobblestone", "count", 100)))), 100L, "items imported");
                helper.assertValueEqual(chest.getItem(0).getCount() + chest.getItem(1).getCount(), 28, "cobblestone left in the chest");
                helper.assertValueEqual(network.stored(Items.COBBLESTONE), 100L, "cobblestone in the network");

                helper.assertValueEqual(moved(helper, "exportItem", () -> bridge.exportItem(computer, "@east", Optional.of(Map.of("name", "minecraft:cobblestone", "count", 10, "toSlot", 6)))), 10L, "items exported to slot 6");
                helper.assertValueEqual(chest.getItem(5).getCount(), 10, "cobblestone in slot 6");

                helper.assertValueEqual(moved(helper, "importItem", () -> bridge.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:cobblestone", "fromSlot", 6)))), 10L, "items imported from slot 6");
                helper.assertTrue(chest.getItem(5).isEmpty(), "slot 6 should be empty again");

                chest.setItem(7, new ItemStack(Items.DIRT));
                helper.assertValueEqual(moved(helper, "exportItem", () -> bridge.exportItem(computer, "@east", Optional.of(Map.of("name", "minecraft:cobblestone", "toSlot", 8)))), 0L, "items exported to a taken slot");
                helper.assertValueEqual(moved(helper, "exportItem", () -> bridge.exportItem(computer, "@east", Optional.of(Map.of("name", "minecraft:cobblestone", "toSlot", 99)))), 0L, "items exported to a missing slot");
                helper.assertValueEqual(network.stored(Items.COBBLESTONE), 100L, "cobblestone in the network after the failed exports");
            })
            .thenSucceed();
    }

    /**
     * Fluid moves between the network and a tank, and stays in the network if the tank holds another fluid.
     */
    private static void movesFluids(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        network.putCell(1, AEItems.FLUID_CELL_1K.stack());
        BlockPos tank = AENetworkFixture.BRIDGE.east();
        TestTanks.place(helper, tank, Fluids.WATER, 3000);
        TestComputer computer = new TestComputer();

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenExecute(() -> {
                MEBridgePeripheral bridge = network.bridge();
                helper.assertValueEqual(moved(helper, "importFluid", () -> bridge.importFluid(computer, "@east", Optional.of(Map.of("name", "minecraft:water", "amount", 1000)))), 1000L, "water imported");
                helper.assertValueEqual(TestTanks.amount(helper, tank), 2000L, "water left in the tank");
                helper.assertValueEqual(water(network), 1000L, "water in the network");

                helper.assertValueEqual(moved(helper, "exportFluid", () -> bridge.exportFluid(computer, "@east", Optional.of(Map.of("name", "minecraft:water", "amount", 400)))), 400L, "water exported");
                helper.assertValueEqual(TestTanks.amount(helper, tank), 2400L, "water in the tank after the export");
                helper.assertValueEqual(water(network), 600L, "water left in the network");

                helper.setBlock(tank, net.minecraft.world.level.block.Blocks.AIR);
                TestTanks.place(helper, tank, Fluids.LAVA, 1000);
                helper.assertValueEqual(moved(helper, "exportFluid", () -> bridge.exportFluid(computer, "@east", Optional.of(Map.of("name", "minecraft:water", "amount", 400)))), 0L, "water exported into a lava tank");
                helper.assertValueEqual(water(network), 600L, "water in the network after the failed export");
            })
            .thenSucceed();
    }

    /**
     * The external storage totals measure the chest and the cauldron behind two storage buses.
     */
    private static void externalStorage(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        BlockPos cable = AENetworkFixture.BRIDGE.south();
        helper.setBlock(cable.south(), net.minecraft.world.level.block.Blocks.CHEST);
        helper.getBlockEntity(cable.south(), ChestBlockEntity.class).setItem(0, new ItemStack(Items.COBBLESTONE, 10));
        helper.setBlock(cable.east(), net.minecraft.world.level.block.Blocks.CAULDRON);

        BlockPos absolute = helper.absolutePos(cable);
        PartHelper.setPart(helper.getLevel(), absolute, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        PartHelper.setPart(helper.getLevel(), absolute, Direction.SOUTH, null, AEParts.STORAGE_BUS.get());
        PartHelper.setPart(helper.getLevel(), absolute, Direction.EAST, null, AEParts.STORAGE_BUS.get());

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenWaitUntil(() -> {
                MEBridgePeripheral bridge = network.bridge();
                // 26 empty slots which take up to 99 items each, and the slot of the cobblestone which takes 64
                helper.assertValueEqual(LuaResults.number(helper, "getMaxExternalItemCount", bridge.getMaxExternalItemCount()), 26L * 99 + 64, "getMaxExternalItemCount()");
                helper.assertValueEqual(LuaResults.number(helper, "getMaxExternalFluidStorage", bridge.getMaxExternalFluidStorage()), 1000L, "getMaxExternalFluidStorage()");
            })
            .thenSucceed();
    }

    /**
     * A disk cell in a drive is mounted on the computers of the bridge until it is taken out.
     */
    private static void mountsDiskCell(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        network.putCell(1, new ItemStack(APItems.AE_DISK_CELL_1M.get()));
        TestComputer computer = new TestComputer();
        network.bridge().attach(computer);

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertValueEqual(computer.mounts().size(), 1, "disks mounted on the computer"))
            .thenExecute(() -> {
                helper.assertTrue(computer.mounts().get("disk") instanceof WritableMount, "the disk should be writable");
                helper.assertTrue(computer.hasEvent("disk"), "the computer should get the disk event");
                network.putCell(1, ItemStack.EMPTY);
            })
            .thenWaitUntil(() -> helper.assertTrue(computer.mounts().isEmpty(), "the disk should be gone after the cell was taken out"))
            .thenSucceed();
    }

    /**
     * Two linked cable tunnels connect the wired networks of the CC cables in front of them.
     */
    private static void cableTunnel(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        BlockPos cable = AENetworkFixture.BRIDGE.south();
        BlockPos absolute = helper.absolutePos(cable);
        for (Direction side : List.of(Direction.EAST, Direction.WEST))
            helper.setBlock(cable.relative(side), ModRegistry.Blocks.CABLE.get().defaultBlockState().setValue(CableBlock.CABLE, true));
        PartHelper.setPart(helper.getLevel(), absolute, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        WiredCableP2PTunnelPart input = PartHelper.setPart(helper.getLevel(), absolute, Direction.EAST, null, AE2Registries.CABLE_P2P_TUNNEL.get());
        WiredCableP2PTunnelPart output = PartHelper.setPart(helper.getLevel(), absolute, Direction.WEST, null, AE2Registries.CABLE_P2P_TUNNEL.get());

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenWaitUntil(() -> helper.assertTrue(input.isActive() && output.isActive(), "the tunnels should be active"))
            .thenExecute(() -> {
                helper.assertTrue(wiredNetwork(helper, cable.east()) != wiredNetwork(helper, cable.west()), "the cables should not be connected before the tunnels are linked");
                P2PService service = P2PService.get(network.grid());
                service.updateFreq(input, service.newFrequency());
                // Link the output like a player does with a memory card
                DataComponentMap.Builder card = DataComponentMap.builder();
                input.exportSettings(SettingsFrom.MEMORY_CARD, card);
                output.importSettings(SettingsFrom.MEMORY_CARD, card.build(), null);
            })
            .thenWaitUntil(() -> helper.assertTrue(wiredNetwork(helper, cable.east()) == wiredNetwork(helper, cable.west()), "the cables should be connected through the tunnels"))
            .thenSucceed();
    }

    private static Object wiredNetwork(GameTestHelper helper, BlockPos cable) {
        WiredElement element = helper.getLevel().getCapability(WiredElementCapability.get(), helper.absolutePos(cable), null);
        return ((WiredNodeImpl) element.getNode()).getNetwork();
    }

    /**
     * The fluid detector passes fluid on up to its limit and reports what went through.
     */
    private static void fluidDetector(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, APBlocks.FLUID_DETECTOR.get());
        TestTanks.place(helper, pos.south(), Fluids.WATER, 1000);
        FluidDetectorPeripheral detector = helper.getBlockEntity(pos, FluidDetectorEntity.class).getPeripheral();
        detector.setTransferRateLimit(250);

        try (Transaction transaction = Transaction.openRoot()) {
            ResourceHandler<FluidResource> front = helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(pos), Direction.NORTH);
            helper.assertValueEqual(front.insert(FluidResource.of(Fluids.WATER), 400, transaction), 250, "water the detector accepts");
            transaction.commit();
        }
        helper.assertValueEqual(TestTanks.amount(helper, pos.south()), 1250L, "water in the tank behind the detector");
        helper.succeedWhen(() -> {
            helper.assertValueEqual(detector.getTransferRate(), 250L, "getTransferRate()");
            helper.assertValueEqual(detector.getLastTransferedId(), "minecraft:water", "getLastTransferedId()");
        });
    }

    private static long moved(GameTestHelper helper, String method, LuaCall call) {
        return LuaResults.number(helper, method, call(call));
    }

    private static long water(AENetworkFixture network) {
        return network.grid().getStorageService().getInventory().getAvailableStacks().get(AEFluidKey.of(Fluids.WATER));
    }

    /**
     * The storage functions report the content and size of the cells in the network.
     */
    private static void readsStorage(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenExecute(() -> network.insert(Items.COBBLESTONE, 100))
            .thenWaitUntil(() -> {
                MEBridgePeripheral bridge = network.bridge();
                Map<Object, Object> item = LuaResults.table(helper, "getItem", LuaResults.value(helper, "getItem", call(() -> bridge.getItem(Map.of("name", "minecraft:cobblestone")))));
                helper.assertValueEqual(((Number) item.get("count")).longValue(), 100L, "getItem(cobblestone).count");

                // Compare with what AE2 itself reports for the cell
                BasicCellInventory cell = BasicCellHandler.INSTANCE.getCellInventory(network.drive().getInternalInventory().getStackInSlot(0), null);
                helper.assertValueEqual(LuaResults.number(helper, "getMaxItemStorage", bridge.getMaxItemStorage()), cell.getTotalBytes(), "getMaxItemStorage()");
                helper.assertValueEqual(LuaResults.number(helper, "getUsedItemStorage", bridge.getUsedItemStorage()), cell.getUsedBytes(), "getUsedItemStorage()");

                List<Object> drives = LuaResults.list(helper, "getDrives", bridge.getDrives());
                helper.assertValueEqual(drives.size(), 1, "number of drives");
                Map<Object, Object> drive = LuaResults.table(helper, "getDrives", drives.getFirst());
                helper.assertValueEqual(drive.get("totalBytes"), cell.getTotalBytes(), "totalBytes of the drive");
                helper.assertValueEqual(drive.get("usedBytes"), cell.getUsedBytes(), "usedBytes of the drive");

                List<Object> cells = LuaResults.list(helper, "getCells", bridge.getCells());
                helper.assertValueEqual(cells.size(), 1, "number of cells");
                helper.assertValueEqual(LuaResults.table(helper, "getCells", cells.getFirst()).get("type"), "ae2:i", "type of a 1k cell");
            })
            .thenSucceed();
    }

    /**
     * craftItem starts a job that the network finishes, and the computer gets the events of the job.
     * Uses a crafting pattern for sticks in a pattern provider next to a molecular assembler.
     */
    private static void craftsItem(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        BlockPos provider = new BlockPos(3, 1, 2);
        BlockPos assembler = new BlockPos(3, 1, 3);
        helper.setBlock(provider, AEBlocks.PATTERN_PROVIDER.block());
        helper.setBlock(assembler, AEBlocks.MOLECULAR_ASSEMBLER.block());
        helper.setBlock(new BlockPos(2, 1, 2), AEBlocks.CRAFTING_STORAGE_1K.block());

        helper.getBlockEntity(provider, PatternProviderBlockEntity.class).getLogic().getPatternInv().setItemDirect(0, stickPattern(helper));
        TestComputer computer = new TestComputer();

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenExecute(() -> network.insert(Items.OAK_PLANKS, 2))
            .thenWaitUntil(() -> helper.assertTrue(LuaResults.value(helper, "isCraftable", call(() -> network.bridge().isCraftable(Map.of("name", "minecraft:stick")))) == Boolean.TRUE, "sticks should be craftable"))
            .thenExecute(() -> LuaResults.value(helper, "craftItem", call(() -> network.bridge().craftItem(computer, filter("minecraft:stick", 4)))))
            // AE2 asks the bridge for its running jobs, e.g. when the bridge joins the network again after a reload
            .thenWaitUntil(() -> helper.assertTrue(network.bridgeEntity().getRunningJobs().stream().anyMatch(job -> job.isCraftingStarted()), "the crafting job should start"))
            .thenExecute(() -> helper.assertValueEqual(network.bridgeEntity().getRequestedJobs().size(), 1, "getRequestedJobs() with a running job"))
            .thenWaitUntil(() -> {
                helper.assertValueEqual(network.stored(Items.STICK), 4L, "crafted sticks in the network");
                helper.assertTrue(computer.hasEvent("ae_crafting"), "the computer should get ae_crafting events, got " + computer.events());
                boolean done = computer.events().stream().anyMatch(event -> StatusConstants.JOB_DONE.toString().equals(event.arguments()[2]));
                helper.assertTrue(done, "the computer should get the JOB_DONE event");
            })
            .thenSucceed();
    }

    @SuppressWarnings("unchecked")
    static ItemStack stickPattern(GameTestHelper helper) {
        ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> key = ResourceKey.create(Registries.RECIPE, Identifier.withDefaultNamespace("stick"));
        RecipeHolder<CraftingRecipe> recipe = (RecipeHolder<CraftingRecipe>) helper.getLevel().getServer().getRecipeManager().byKey(key)
            .orElseThrow(() -> helper.assertionException("The vanilla stick recipe is missing"));

        ItemStack[] grid = new ItemStack[9];
        java.util.Arrays.fill(grid, ItemStack.EMPTY);
        grid[0] = new ItemStack(Items.OAK_PLANKS);
        grid[3] = new ItemStack(Items.OAK_PLANKS);
        return PatternDetailsHelper.encodeCraftingPattern(recipe, grid, new ItemStack(Items.STICK, 4), false, false);
    }

    static ObjectArguments filter(String name, int count) {
        return new ObjectArguments(Map.of("name", name, "count", count));
    }

    /**
     * Calls a peripheral method that can throw a LuaException; a LuaException means the method rejected its
     * arguments, which is always a test failure here.
     */
    static MethodResult call(LuaCall call) {
        try {
            return call.run();
        } catch (LuaException e) {
            throw new IllegalStateException("The peripheral threw a LuaException: " + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    interface LuaCall {
        MethodResult run() throws LuaException;
    }
}
