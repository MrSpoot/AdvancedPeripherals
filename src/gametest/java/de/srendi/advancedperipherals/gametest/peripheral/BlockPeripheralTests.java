package de.srendi.advancedperipherals.gametest.peripheral;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.ObjectArguments;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.BlockReaderPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.DistanceDetectorPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.EnvironmentDetectorPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.GeoScannerPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.NBTStoragePeripheral;
import de.srendi.advancedperipherals.common.blocks.base.PeripheralBlockEntity;
import de.srendi.advancedperipherals.common.blocks.blockentities.DistanceDetectorEntity;
import de.srendi.advancedperipherals.common.blocks.blockentities.NBTStorageEntity;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.List;
import java.util.Map;

/**
 * Tests for the block peripherals that need no other mod.
 */
public final class BlockPeripheralTests {

    private static final BlockPos PERIPHERAL = new BlockPos(2, 1, 2);
    // The peripherals face north by default, so the block in front of them is at z - 1
    private static final BlockPos IN_FRONT = PERIPHERAL.north();

    private BlockPeripheralTests() {
    }

    public static void register() {
        TestRegistry.add("block_reader_reads_block", 20, BlockPeripheralTests::blockReader);
        TestRegistry.add("nbt_storage_keeps_data", 20, BlockPeripheralTests::nbtStorage);
        TestRegistry.add("environment_detector_reads_world", 40, BlockPeripheralTests::environmentDetector);
        TestRegistry.add("geo_scanner_finds_blocks", 20, BlockPeripheralTests::geoScanner);
        TestRegistry.add("distance_detector_measures", 40, BlockPeripheralTests::distanceDetector);
    }

    /**
     * The block reader reads the name, block states and block entity data of the block in front of it.
     */
    private static void blockReader(GameTestHelper helper) {
        BlockReaderPeripheral reader = place(helper, APBlocks.BLOCK_READER.get(), BlockReaderPeripheral.class);
        helper.assertTrue(reader.getBlockName() == null, "getBlockName() with air in front should be nil");
        helper.assertTrue(reader.getBlockData() == null, "getBlockData() with air in front should be nil");

        helper.setBlock(IN_FRONT, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, net.minecraft.core.Direction.EAST));
        helper.getBlockEntity(IN_FRONT, ChestBlockEntity.class).setItem(3, new ItemStack(Items.DIAMOND, 7));

        helper.assertValueEqual(reader.getBlockName(), "minecraft:chest", "getBlockName()");
        helper.assertTrue(reader.hasBlockEntity(), "hasBlockEntity() of a chest");
        Map<Object, Object> states = LuaResults.table(helper, "getBlockState().state", reader.getBlockState().get("state"));
        helper.assertValueEqual(states.get("facing"), "east", "getBlockState().state.facing");

        Map<Object, Object> data = LuaResults.table(helper, "getBlockData", reader.getBlockData());
        List<?> items = (List<?>) data.get("Items");
        helper.assertTrue(items != null && items.size() == 1, "getBlockData().Items should hold the diamonds, data was " + data);
        Map<Object, Object> item = LuaResults.table(helper, "getBlockData().Items[1]", items.getFirst());
        helper.assertValueEqual(item.get("id"), "minecraft:diamond", "id of the item in the chest");
        helper.assertValueEqual(((Number) item.get("count")).intValue(), 7, "count of the item in the chest");

        helper.setBlock(IN_FRONT, Blocks.STONE);
        helper.assertFalse(reader.hasBlockEntity(), "hasBlockEntity() of stone");
        helper.succeed();
    }

    /**
     * Data written to the NBT storage can be read back, including after the world was saved and loaded again.
     */
    private static void nbtStorage(GameTestHelper helper) {
        NBTStoragePeripheral storage = place(helper, APBlocks.NBT_STORAGE.get(), NBTStoragePeripheral.class);

        LuaResults.value(helper, "save", call(helper, () -> storage.save(new ObjectArguments(Map.of("name", "base", "level", 3.0, "nested", Map.of("on", true))))));
        Map<Object, Object> read = LuaResults.table(helper, "load", LuaResults.value(helper, "load", storage.load()));
        helper.assertValueEqual(read.get("name"), "base", "load().name after saving a table");
        helper.assertValueEqual(((Number) read.get("level")).doubleValue(), 3.0, "load().level after saving a table");
        helper.assertTrue(read.get("nested") instanceof Map<?, ?> nested && nested.get("on") != null, "load().nested after saving a table, was " + read);

        LuaResults.value(helper, "save", call(helper, () -> storage.save(new ObjectArguments("{name: \"snbt\", count: 5}"))));
        read = LuaResults.table(helper, "load", LuaResults.value(helper, "load", storage.load()));
        helper.assertValueEqual(read.get("name"), "snbt", "load().name after saving SNBT");
        helper.assertTrue(read.get("level") == null, "saving should replace the old data");

        Object[] invalid = call(helper, () -> storage.save(new ObjectArguments("{not snbt"))).getResult();
        helper.assertTrue(invalid[1] != null, "saving invalid SNBT should return an error");

        NBTStorageEntity reloaded = (NBTStorageEntity) Persistence.reload(helper, PERIPHERAL);
        helper.assertValueEqual(reloaded.getStored().getStringOr("name", null), "snbt", "stored name after a save and load");
        helper.succeed();
    }

    /**
     * The environment detector reports the world around it, and scanEntities finds entities near it.
     */
    private static void environmentDetector(GameTestHelper helper) {
        EnvironmentDetectorPeripheral detector = place(helper, APBlocks.ENVIRONMENT_DETECTOR.get(), EnvironmentDetectorPeripheral.class);
        helper.spawn(EntityType.COW, new BlockPos(4, 1, 4));

        helper.assertValueEqual(detector.getDimension(), "minecraft:overworld", "getDimension()");
        helper.assertTrue(detector.listDimensions().contains("minecraft:the_end"), "listDimensions() should contain the_end");
        helper.assertTrue(detector.getBiome().contains(":"), "getBiome() should be a biome id, was " + detector.getBiome());
        helper.assertValueEqual(detector.getTime(), helper.getLevel().getDefaultClockTime(), "getTime() (the day time)");
        Object[] moon = detector.getMoon().getResult();
        helper.assertTrue((int) moon[0] >= 0 && (int) moon[0] < 8, "the first value of getMoon() should be a moon phase, was " + moon[0]);
        helper.assertTrue(moon[1] instanceof String name && !name.isEmpty(), "the second value of getMoon() should be its name, was " + moon[1]);
        helper.assertValueEqual(detector.isRaining(), helper.getLevel().isRaining(), "isRaining()");
        helper.assertValueEqual(detector.isSunny(), !helper.getLevel().isRaining() && !helper.getLevel().isThundering(), "isSunny()");
        helper.assertTrue(detector.getSkyLightLevel() >= 0 && detector.getSkyLightLevel() <= 15, "getSkyLightLevel()");

        List<Object> entities = LuaResults.list(helper, "scanEntities", call(helper, () -> detector.scanEntities(new ObjectArguments(4))));
        boolean foundCow = entities.stream().anyMatch(entity -> "minecraft:cow".equals(LuaResults.table(helper, "scanEntities", entity).get("name")));
        helper.assertTrue(foundCow, "scanEntities(4) should find the cow, found " + entities);
        helper.succeed();
    }

    /**
     * The geo scanner lists the blocks around it with their position relative to the scanner, and chunkAnalyze
     * counts the ores in the chunk.
     */
    private static void geoScanner(GameTestHelper helper) {
        GeoScannerPeripheral scanner = place(helper, APBlocks.GEO_SCANNER.get(), GeoScannerPeripheral.class);
        helper.setBlock(PERIPHERAL.offset(1, 0, 1), Blocks.DIAMOND_ORE);

        List<Object> blocks = LuaResults.list(helper, "scanBlocks", call(helper, () -> scanner.scanBlocks(new ObjectArguments(2))));
        Map<Object, Object> ore = blocks.stream()
            .map(block -> LuaResults.table(helper, "scanBlocks", block))
            .filter(block -> "minecraft:diamond_ore".equals(block.get("name")))
            .findFirst()
            .orElseThrow(() -> helper.assertionException("scanBlocks(2) should find the diamond ore, found " + blocks));
        helper.assertValueEqual(ore.get("x"), 1.0, "x of the ore relative to the scanner");
        helper.assertValueEqual(ore.get("y"), 0.0, "y of the ore relative to the scanner");
        helper.assertValueEqual(ore.get("z"), 1.0, "z of the ore relative to the scanner");

        // The scan put the scanner on cooldown
        Object[] again = call(helper, () -> scanner.scanBlocks(new ObjectArguments(2))).getResult();
        helper.assertTrue(again.length > 1 && again[1] != null, "a second scan right away should fail because of the cooldown");
        helper.succeed();
    }

    /**
     * The distance detector measures the space up to the block in front of it, on demand and periodically.
     */
    private static void distanceDetector(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 7);
        helper.setBlock(pos, APBlocks.DISTANCE_DETECTOR.get());
        DistanceDetectorPeripheral detector = helper.getBlockEntity(pos, DistanceDetectorEntity.class).getPeripheral();
        helper.assertValueEqual(detector.calculateDistance(), -1.0, "calculateDistance() with nothing in front");

        helper.setBlock(pos.north(4), Blocks.STONE);
        helper.assertValueEqual(detector.calculateDistance(), 3.0, "calculateDistance() with 3 blocks of air in front");
        detector.setMaxRangeLua(2);
        helper.assertValueEqual(detector.calculateDistance(), -1.0, "calculateDistance() to a block out of range");
        detector.setMaxRangeLua(8);

        helper.setBlock(pos.north(2), Blocks.STONE);
        detector.setCalculatePeriodicallyLua(true);
        helper.succeedWhen(() -> helper.assertValueEqual(detector.getDistance(), 1.0, "getDistance() while calculating periodically"));
    }

    static <T> T place(GameTestHelper helper, net.minecraft.world.level.block.Block block, Class<T> peripheralClass) {
        helper.setBlock(PERIPHERAL, block);
        BlockEntity entity = helper.getBlockEntity(PERIPHERAL, BlockEntity.class);
        if (!(entity instanceof PeripheralBlockEntity<?> peripheralEntity) || peripheralEntity.getPeripheral() == null)
            throw helper.assertionException(block + " has no peripheral, is it disabled in the config?");
        return peripheralClass.cast(peripheralEntity.getPeripheral());
    }

    static MethodResult call(GameTestHelper helper, LuaCall call) {
        try {
            return call.run();
        } catch (LuaException e) {
            throw helper.assertionException("The peripheral threw a LuaException: " + e.getMessage());
        }
    }

    /**
     * Calls a peripheral method that returns its value directly and can throw a LuaException.
     */
    static <T> T lua(GameTestHelper helper, LuaSupplier<T> call) {
        try {
            return call.get();
        } catch (LuaException e) {
            throw helper.assertionException("The peripheral threw a LuaException: " + e.getMessage());
        }
    }

    @FunctionalInterface
    interface LuaSupplier<T> {
        T get() throws LuaException;
    }

    @FunctionalInterface
    interface LuaCall {
        MethodResult run() throws LuaException;
    }
}
