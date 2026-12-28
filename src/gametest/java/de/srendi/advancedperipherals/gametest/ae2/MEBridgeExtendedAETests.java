package de.srendi.advancedperipherals.gametest.ae2;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.parts.PartHelper;
import appeng.api.util.AEColor;
import appeng.core.definitions.AEParts;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.glodblock.github.extendedae.common.parts.PartPreciseStorageBus;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.MEBridgePeripheral;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.List;
import java.util.Map;

/**
 * ME Bridge tests for the parts of ExtendedAE that do not extend the AE2 classes.
 */
public final class MEBridgeExtendedAETests {

    private MEBridgeExtendedAETests() {
    }

    public static void register() {
        TestRegistry.add("me_bridge_extendedae_drive", 100, MEBridgeExtendedAETests::extendedDrive);
        TestRegistry.add("me_bridge_extendedae_cells", 100, MEBridgeExtendedAETests::extendedCells);
        TestRegistry.add("me_bridge_extendedae_storage_bus", 100, MEBridgeExtendedAETests::preciseStorageBus);
    }

    /**
     * The ME Extended Drive (20 cell slots) is listed by getDrives and its cells count towards the storage.
     */
    private static void extendedDrive(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper, EAESingletons.EX_DRIVE.get());

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenWaitUntil(() -> {
                MEBridgePeripheral bridge = network.bridge();
                List<Object> drives = LuaResults.list(helper, "getDrives", bridge.getDrives());
                helper.assertValueEqual(drives.size(), 1, "number of drives");
                helper.assertValueEqual(LuaResults.table(helper, "getDrives", drives.getFirst()).get("totalBytes"), 1024L, "totalBytes of the extended drive");
                helper.assertTrue(LuaResults.number(helper, "getMaxItemStorage", bridge.getMaxItemStorage()) > 0, "the cell in the extended drive should count towards getMaxItemStorage()");
            })
            .thenSucceed();
    }

    /**
     * Infinity and void cells are listed with their cellType, next to normal cells.
     */
    private static void extendedCells(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        network.putCell(1, new ItemStack(EAESingletons.INFINITY_COBBLESTONE_CELL.get()));
        network.putCell(2, new ItemStack(EAESingletons.VOID_CELL.get()));

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenWaitUntil(() -> {
                List<Object> cells = LuaResults.list(helper, "getCells", network.bridge().getCells());
                helper.assertValueEqual(cells.size(), 3, "number of cells (1k, infinity, void)");

                Map<Object, Object> infinity = findCell(helper, cells, "infinity");
                Map<Object, Object> resource = LuaResults.table(helper, "infinity cell resource", infinity.get("resource"));
                helper.assertValueEqual(resource.get("name"), "minecraft:cobblestone", "resource of the infinity cobblestone cell");
                findCell(helper, cells, "void");

                // getDrives lists the same cells
                Map<Object, Object> drive = LuaResults.table(helper, "getDrives", LuaResults.list(helper, "getDrives", network.bridge().getDrives()).getFirst());
                helper.assertValueEqual(((Map<?, ?>) drive.get("cells")).size(), 3, "number of cells in the drive");
            })
            .thenSucceed();
    }

    /**
     * Storage connected through the ExtendedAE precise storage bus counts as external storage.
     */
    private static void preciseStorageBus(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        BlockPos busPos = new BlockPos(3, 1, 2);
        BlockPos chestPos = new BlockPos(3, 1, 3);

        helper.setBlock(chestPos, net.minecraft.world.level.block.Blocks.CHEST);
        ChestBlockEntity chest = helper.getBlockEntity(chestPos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 10));
        chest.setItem(1, new ItemStack(Items.DIRT, 5));

        BlockPos absoluteBus = helper.absolutePos(busPos);
        PartHelper.setPart(helper.getLevel(), absoluteBus, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        PartPreciseStorageBus bus = PartHelper.setPart(helper.getLevel(), absoluteBus, Direction.SOUTH, null, EAESingletons.PRECISE_STORAGE_BUS.get());
        helper.assertTrue(bus != null, "the precise storage bus could not be placed");
        bus.getConfig().setStack(0, new GenericStack(AEItemKey.of(Items.COBBLESTONE), 1));

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenWaitUntil(() -> {
                MEBridgePeripheral bridge = network.bridge();
                helper.assertTrue(LuaResults.number(helper, "getMaxExternalItemStorage", bridge.getMaxExternalItemStorage()) > 0, "the chest behind the precise storage bus should count as external storage");
                helper.assertValueEqual(LuaResults.number(helper, "getUsedExternalItemCount", bridge.getUsedExternalItemCount()), 15L, "getUsedExternalItemCount()");
            })
            .thenSucceed();
    }

    private static Map<Object, Object> findCell(GameTestHelper helper, List<Object> cells, String cellType) {
        for (Object cell : cells) {
            Map<Object, Object> table = LuaResults.table(helper, "getCells", cell);
            if (cellType.equals(table.get("cellType")))
                return table;
        }
        throw helper.assertionException("getCells() has no cell with cellType \"" + cellType + "\": " + cells);
    }
}
