package de.srendi.advancedperipherals.gametest.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.MEBridgePeripheral;
import de.srendi.advancedperipherals.common.blocks.blockentities.MEBridgeEntity;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * A small ME network for the ME Bridge tests: a creative energy cell, a drive with a 1k item cell and an ME Bridge in
 * a row. Adjacent AE2 blocks connect to each other, so no cables or controller are needed (an ad-hoc network has 8
 * channels, enough for every test).
 * <p>
 * Layout, x from 1 to 3 at y = 1, z = 1: energy cell, drive, ME Bridge. Tests add their own blocks from x = 4 on.
 */
public final class AENetworkFixture {

    public static final BlockPos ENERGY = new BlockPos(1, 1, 1);
    public static final BlockPos DRIVE = new BlockPos(2, 1, 1);
    public static final BlockPos BRIDGE = new BlockPos(3, 1, 1);

    private final GameTestHelper helper;

    private AENetworkFixture(GameTestHelper helper) {
        this.helper = helper;
    }

    /**
     * Builds the network with the given drive block (the AE2 drive or a drive from an addon) and puts a 1k item
     * cell in its first slot.
     */
    public static AENetworkFixture build(GameTestHelper helper, Block drive) {
        helper.setBlock(ENERGY, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(DRIVE, drive);
        helper.setBlock(BRIDGE, APBlocks.ME_BRIDGE.get());

        AENetworkFixture fixture = new AENetworkFixture(helper);
        fixture.drive().getInternalInventory().setItemDirect(0, AEItems.ITEM_CELL_1K.stack());
        return fixture;
    }

    public static AENetworkFixture build(GameTestHelper helper) {
        return build(helper, AEBlocks.DRIVE.block());
    }

    public MEBridgeEntity bridgeEntity() {
        return helper.getBlockEntity(BRIDGE, MEBridgeEntity.class);
    }

    public MEBridgePeripheral bridge() {
        MEBridgePeripheral peripheral = bridgeEntity().getPeripheral();
        if (peripheral == null)
            throw helper.assertionException("The ME Bridge has no peripheral, is it disabled in the config?");
        return peripheral;
    }

    public DriveBlockEntity drive() {
        return helper.getBlockEntity(DRIVE, DriveBlockEntity.class);
    }

    /**
     * @return the grid of the ME Bridge, fails the test if the network did not form yet
     */
    public IGrid grid() {
        IGrid grid = bridgeEntity().getMainNode().getGrid();
        if (grid == null)
            throw helper.assertionException("The ME Bridge is not on a grid yet");
        return grid;
    }

    /**
     * Fails until the network booted and its storage accepts items. The grid reports "booted" a tick before the drive
     * mounted its cells, so waiting for the boot alone is not enough to use the storage.
     */
    public void assertBooted() {
        helper.assertTrue(bridge().isConnected(), "The ME Bridge should be connected to the booted network");
        long accepted = grid().getStorageService().getInventory().insert(AEItemKey.of(Items.STONE), 1, Actionable.SIMULATE, IActionSource.empty());
        helper.assertValueEqual(accepted, 1L, "items the network storage accepts");
    }

    /**
     * Puts items directly into the network storage, like a player using a terminal would.
     */
    public void insert(Item item, long amount) {
        long inserted = grid().getStorageService().getInventory().insert(AEItemKey.of(item), amount, Actionable.MODULATE, IActionSource.empty());
        helper.assertValueEqual(inserted, amount, "inserted amount of " + item);
    }

    public long stored(Item item) {
        return grid().getStorageService().getInventory().getAvailableStacks().get(AEItemKey.of(item));
    }

    public void putCell(int slot, ItemStack cell) {
        drive().getInternalInventory().setItemDirect(slot, cell);
    }
}
