package de.srendi.advancedperipherals.gametest.rs;

import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.node.GraphNetworkComponent;
import com.refinedmods.refinedstorage.api.network.node.NetworkNode;
import com.refinedmods.refinedstorage.common.autocrafting.CraftingPatternState;
import com.refinedmods.refinedstorage.common.autocrafting.PatternState;
import com.refinedmods.refinedstorage.common.autocrafting.autocrafter.AutocrafterBlockEntity;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternType;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.refinedmods.refinedstorage.common.storage.diskdrive.AbstractDiskDriveBlockEntity;
import dan200.computercraft.api.lua.ObjectArguments;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.RSBridgePeripheral;
import de.srendi.advancedperipherals.common.blocks.blockentities.RSBridgeEntity;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.util.StatusConstants;
import de.srendi.advancedperipherals.common.util.inventory.BasicCraftJob;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import de.srendi.advancedperipherals.gametest.TestTanks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/**
 * RS Bridge tests with a small Refined Storage network: a creative controller, a disk drive with a 1k disk and the
 * bridge in a row (adjacent RS devices connect without cables), and a chest east of the bridge.
 */
public final class RSBridgeTests {

    private static final BlockPos CONTROLLER = new BlockPos(1, 1, 1);
    private static final BlockPos DRIVE = new BlockPos(2, 1, 1);
    private static final BlockPos BRIDGE = new BlockPos(3, 1, 1);
    private static final BlockPos CHEST = new BlockPos(4, 1, 1);

    private RSBridgeTests() {
    }

    public static void register() {
        TestRegistry.add("rs_bridge_alone", 20, RSBridgeTests::alone);
        TestRegistry.add("rs_bridge_moves_items", 100, RSBridgeTests::movesItems);
        if (ModList.get().isLoaded("ae2"))
            TestRegistry.add("rs_bridge_moves_fluids", 100, RSBridgeTests::movesFluids);
        TestRegistry.add("rs_bridge_finishes_job", 200, RSBridgeTests::finishesJob);
        TestRegistry.add("rs_bridge_cancels_job", 200, helper -> cancelsJob(helper, true));
        TestRegistry.add("rs_bridge_job_canceled_by_network", 200, helper -> cancelsJob(helper, false));
        TestRegistry.add("rs_bridge_leaves_network_when_broken", 100, RSBridgeTests::leavesNetwork);
    }

    /**
     * A bridge without a network answers instead of throwing.
     */
    private static void alone(GameTestHelper helper) {
        helper.setBlock(BRIDGE, APBlocks.RS_BRIDGE.get());
        RSBridgePeripheral bridge = bridge(helper);
        helper.succeedWhen(() -> {
            helper.assertValueEqual(bridge.isOnline(), false, "isOnline() without a controller");
            LuaResults.list(helper, "getItems", call(helper, () -> bridge.getItems(Optional.empty())));
            LuaResults.number(helper, "getMaxItemStorage", bridge.getMaxItemStorage());
        });
    }

    /**
     * Items imported from the chest are stored on the disk and reported by getItem and the storage functions, and
     * can be exported back.
     */
    private static void movesItems(GameTestHelper helper) {
        buildNetwork(helper);
        ChestBlockEntity chest = helper.getBlockEntity(CHEST, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        TestComputer computer = new TestComputer();

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertValueEqual(bridge(helper).isOnline(), true, "isOnline() with a creative controller"))
            .thenWaitUntil(() -> helper.assertTrue(LuaResults.number(helper, "getMaxItemStorage", bridge(helper).getMaxItemStorage()) > 0, "the disk should count towards getMaxItemStorage()"))
            .thenExecute(() -> {
                RSBridgePeripheral bridge = bridge(helper);
                long imported = LuaResults.number(helper, "importItem", call(helper, () -> bridge.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:cobblestone", "count", 40)))));
                helper.assertValueEqual(imported, 40L, "items importItem moved");
                helper.assertValueEqual(chest.getItem(0).getCount(), 24, "cobblestone left in the chest");

                Map<Object, Object> item = LuaResults.table(helper, "getItem", LuaResults.value(helper, "getItem", call(helper, () -> bridge.getItem(Map.of("name", "minecraft:cobblestone")))));
                helper.assertValueEqual(((Number) item.get("count")).longValue(), 40L, "getItem(cobblestone).count");
                helper.assertValueEqual(LuaResults.number(helper, "getUsedItemStorage", bridge.getUsedItemStorage()), 40L, "getUsedItemStorage()");
                helper.assertValueEqual(LuaResults.list(helper, "getDrives", bridge.getDrives()).size(), 1, "number of drives");

                long exported = LuaResults.number(helper, "exportItem", call(helper, () -> bridge.exportItem(computer, "@east", Optional.of(Map.of("name", "minecraft:cobblestone", "count", 10)))));
                helper.assertValueEqual(exported, 10L, "items exportItem moved");
                helper.assertValueEqual(chest.getItem(0).getCount(), 34, "cobblestone in the chest after the export");
            })
            .thenSucceed();
    }

    /**
     * Fluid moves between the network and a tank.
     */
    private static void movesFluids(GameTestHelper helper) {
        buildNetwork(helper);
        insertDisk(helper, 1, "64b_fluid_storage_disk");
        TestTanks.place(helper, CHEST, Fluids.WATER, 3000);
        TestComputer computer = new TestComputer();

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(LuaResults.number(helper, "getMaxFluidStorage", bridge(helper).getMaxFluidStorage()) > 0, "the disk should count towards getMaxFluidStorage()"))
            .thenExecute(() -> {
                RSBridgePeripheral bridge = bridge(helper);
                helper.assertValueEqual(LuaResults.number(helper, "importFluid", call(helper, () -> bridge.importFluid(computer, "@east", Optional.of(Map.of("name", "minecraft:water", "amount", 1000))))), 1000L, "water imported");
                helper.assertValueEqual(TestTanks.amount(helper, CHEST), 2000L, "water left in the tank");
                helper.assertValueEqual(LuaResults.number(helper, "getUsedFluidStorage", bridge.getUsedFluidStorage()), 1000L, "getUsedFluidStorage()");

                helper.assertValueEqual(LuaResults.number(helper, "exportFluid", call(helper, () -> bridge.exportFluid(computer, "@east", Optional.of(Map.of("name", "minecraft:water", "amount", 400))))), 400L, "water exported");
                helper.assertValueEqual(TestTanks.amount(helper, CHEST), 2400L, "water in the tank after the export");
                helper.assertValueEqual(LuaResults.number(helper, "getUsedFluidStorage", bridge.getUsedFluidStorage()), 600L, "getUsedFluidStorage() after the export");
            })
            .thenSucceed();
    }

    /**
     * A finished job is reported as done and not as canceled, also when the bridge changed its network before.
     */
    private static void finishesJob(GameTestHelper helper) {
        // The bridge and the controller start in networks of their own, the drive between them then connects the two
        helper.setBlock(CONTROLLER, rsBlock("creative_controller"));
        helper.setBlock(BRIDGE, APBlocks.RS_BRIDGE.get());
        NetworkNode bridgeNode = helper.getBlockEntity(BRIDGE, RSBridgeEntity.class).getNode();
        TestComputer computer = new TestComputer();
        AtomicReference<BasicCraftJob> job = new AtomicReference<>();
        AtomicReference<Network> firstNetwork = new AtomicReference<>();

        helper.startSequence()
            .thenIdle(5)
            .thenExecute(() -> {
                firstNetwork.set(bridgeNode.getNetwork());
                helper.assertTrue(firstNetwork.get() != null, "the bridge should have a network of its own");
            })
            .thenExecute(() -> buildCraftingNetwork(helper, 2))
            .thenWaitUntil(() -> importPlanks(helper, computer, 2))
            .thenExecute(() -> helper.assertTrue(bridgeNode.getNetwork() != firstNetwork.get(), "the bridge should be in another network now"))
            .thenExecute(() -> {
                job.set(craftSticks(helper, computer, 4));
                helper.assertFalse(job.get().cancel(), "cancel() before the job started");
                LuaResults.list(helper, "getCraftingTasks", bridge(helper).getCraftingTasks());
            })
            .thenWaitUntil(() -> assertLastEvent(helper, computer, StatusConstants.JOB_DONE))
            .thenIdle(5)
            .thenExecute(() -> {
                assertLastEvent(helper, computer, StatusConstants.JOB_DONE);
                helper.assertTrue(job.get().isDone(), "isDone() of the finished job");
                helper.assertFalse(job.get().isCanceled(), "isCanceled() of the finished job");
                helper.assertFalse(job.get().hasErrorOccurred(), "hasErrorOccurred() of the finished job");
            })
            .thenSucceed();
    }

    /**
     * A canceled job is reported as canceled and not as done, whether the program canceled the job itself or the task
     * was canceled in the network, like the autocrafting monitor does.
     */
    private static void cancelsJob(GameTestHelper helper, boolean throughJob) {
        buildCraftingNetwork(helper, 64);
        TestComputer computer = new TestComputer();
        AtomicReference<BasicCraftJob> job = new AtomicReference<>();

        helper.startSequence()
            .thenWaitUntil(() -> importPlanks(helper, computer, 64))
            .thenExecute(() -> job.set(craftSticks(helper, computer, 128)))
            .thenWaitUntil(() -> assertLastEvent(helper, computer, StatusConstants.CRAFTING_STARTED))
            .thenIdle(15)
            .thenExecute(() -> {
                helper.assertFalse(job.get().isDone() || job.get().isCanceled(), "the job should still be running");
                if (throughJob)
                    helper.assertTrue(job.get().cancel(), "cancel() of the running job");
                else
                    helper.assertValueEqual(LuaResults.number(helper, "cancelCraftingTasks", call(helper, () -> bridge(helper).cancelCraftingTasks(Map.of("name", "minecraft:stick")))), 1L, "canceled tasks");
            })
            .thenWaitUntil(() -> assertLastEvent(helper, computer, StatusConstants.JOB_CANCELED))
            .thenExecute(() -> {
                helper.assertTrue(job.get().isCanceled(), "isCanceled() of the canceled job");
                helper.assertFalse(job.get().isDone(), "isDone() of the canceled job");
                helper.assertFalse(job.get().cancel(), "cancel() of the canceled job");
            })
            .thenSucceed();
    }

    private static void buildCraftingNetwork(GameTestHelper helper, int planks) {
        buildNetwork(helper);
        helper.getBlockEntity(CHEST, ChestBlockEntity.class).setItem(0, new ItemStack(Items.OAK_PLANKS, planks));

        ItemStack pattern = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("refinedstorage", "pattern")));
        pattern.set(DataComponents.INSTANCE.getPatternState(), new PatternState(UUID.randomUUID(), PatternType.CRAFTING));
        pattern.set(DataComponents.INSTANCE.getCraftingPatternState(), new CraftingPatternState(false, CraftingInput.ofPositioned(1, 2, List.of(new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.OAK_PLANKS)))));
        helper.setBlock(DRIVE.above(), rsBlock("autocrafter"));
        helper.getBlockEntity(DRIVE.above(), AutocrafterBlockEntity.class).getPatternContainer().setItem(0, pattern);
    }

    /**
     * Fails until the network can craft sticks and has the planks for them.
     */
    private static void importPlanks(GameTestHelper helper, TestComputer computer, int count) {
        RSBridgePeripheral bridge = bridge(helper);
        helper.assertValueEqual(LuaResults.value(helper, "isCraftable", call(helper, () -> bridge.isCraftable(Map.of("name", "minecraft:stick")))), true, "isCraftable(stick)");
        helper.assertTrue(LuaResults.number(helper, "getMaxItemStorage", bridge.getMaxItemStorage()) > 0, "the disk should be in the network");
        helper.assertValueEqual(LuaResults.number(helper, "importItem", call(helper, () -> bridge.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:oak_planks", "count", count))))), (long) count, "imported planks");
    }

    private static BasicCraftJob craftSticks(GameTestHelper helper, TestComputer computer, int count) {
        return (BasicCraftJob) LuaResults.value(helper, "craftItem", call(helper, () -> bridge(helper).craftItem(computer, new ObjectArguments(Map.of("name", "minecraft:stick", "count", count)))));
    }

    private static void assertLastEvent(GameTestHelper helper, TestComputer computer, StatusConstants status) {
        helper.assertTrue(!computer.events().isEmpty(), "the computer should get events");
        helper.assertValueEqual(computer.events().getLast().arguments()[2], status.toString(), "last crafting event");
    }

    /**
     * A broken bridge must leave the network, like every Refined Storage device does, so the network does not keep
     * a node that no longer exists (which still uses energy).
     */
    private static void leavesNetwork(GameTestHelper helper) {
        buildNetwork(helper);
        NetworkNode bridgeNode = helper.getBlockEntity(BRIDGE, RSBridgeEntity.class).getNode();

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(networkHas(helper, bridgeNode), "the bridge should join the network of the drive"))
            .thenExecute(() -> helper.setBlock(BRIDGE, net.minecraft.world.level.block.Blocks.AIR))
            .thenWaitUntil(() -> helper.assertFalse(networkHas(helper, bridgeNode), "the broken bridge should no longer be in the network"))
            .thenSucceed();
    }

    private static boolean networkHas(GameTestHelper helper, NetworkNode node) {
        Network network = helper.getBlockEntity(DRIVE, AbstractDiskDriveBlockEntity.class).getNetworkForItem();
        if (network == null)
            return false;
        return network.getComponent(GraphNetworkComponent.class).getContainers().stream().anyMatch(container -> container.getNode() == node);
    }

    private static void buildNetwork(GameTestHelper helper) {
        helper.setBlock(CONTROLLER, rsBlock("creative_controller"));
        helper.setBlock(DRIVE, rsBlock("disk_drive"));
        helper.setBlock(BRIDGE, APBlocks.RS_BRIDGE.get());
        helper.setBlock(CHEST, net.minecraft.world.level.block.Blocks.CHEST);
        insertDisk(helper, 0, "1k_storage_disk");
    }

    private static void insertDisk(GameTestHelper helper, int slot, String id) {
        ItemStack disk = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("refinedstorage", id)));
        // A disk gets its storage the first time it is in a player inventory
        disk.getItem().inventoryTick(disk, helper.getLevel(), helper.makeMockPlayer(GameType.SURVIVAL), null);
        helper.getBlockEntity(DRIVE, AbstractDiskDriveBlockEntity.class).getDiskInventory().setItem(slot, disk);
    }

    private static Block rsBlock(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("refinedstorage", id));
    }

    private static RSBridgePeripheral bridge(GameTestHelper helper) {
        RSBridgePeripheral bridge = helper.getBlockEntity(BRIDGE, RSBridgeEntity.class).getPeripheral();
        if (bridge == null)
            throw helper.assertionException("The RS Bridge has no peripheral, is it disabled in the config?");
        return bridge;
    }

    private static dan200.computercraft.api.lua.MethodResult call(GameTestHelper helper, LuaCall call) {
        try {
            return call.run();
        } catch (dan200.computercraft.api.lua.LuaException e) {
            throw helper.assertionException("The peripheral threw a LuaException: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface LuaCall {
        dan200.computercraft.api.lua.MethodResult run() throws dan200.computercraft.api.lua.LuaException;
    }
}
