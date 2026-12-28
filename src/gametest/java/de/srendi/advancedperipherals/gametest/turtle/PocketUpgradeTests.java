package de.srendi.advancedperipherals.gametest.turtle;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.ObjectArguments;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.IPocketAccess;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeData;
import de.srendi.advancedperipherals.common.addons.computercraft.owner.PocketPeripheralOwner;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.ChatBoxPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.DistanceDetectorPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.EnvironmentDetectorPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.GeoScannerPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.InventoryManagerPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.PlayerDetectorPeripheral;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * Tests for the pocket computer upgrades, with a pocket computer held by a mock player.
 */
public final class PocketUpgradeTests {

    private static final BlockPos HOLDER = new BlockPos(4, 1, 4);

    private PocketUpgradeTests() {
    }

    public static void register() {
        add("environment_pocket", "environment_detector", (helper, peripheral) ->
            helper.assertValueEqual(((EnvironmentDetectorPeripheral) peripheral).getDimension(), "minecraft:overworld", "getDimension()"));
        add("geoscanner_pocket", "geo_scanner", (helper, peripheral) -> {
            helper.setBlock(HOLDER.east(), Blocks.DIAMOND_ORE);
            List<Object> blocks = LuaResults.list(helper, "scanBlocks", call(helper, () -> ((GeoScannerPeripheral) peripheral).scanBlocks(new ObjectArguments(1))));
            Map<Object, Object> ore = blocks.stream()
                .map(block -> LuaResults.table(helper, "scanBlocks", block))
                .filter(block -> "minecraft:diamond_ore".equals(block.get("name")))
                .findFirst()
                .orElseThrow(() -> helper.assertionException("scanBlocks(1) should find the ore next to the player, found " + blocks));
            helper.assertValueEqual(ore.get("x"), 1.0, "x of the ore relative to the player");
            helper.assertValueEqual(ore.get("z"), 0.0, "z of the ore relative to the player");
        });
        add("player_pocket", "player_detector", (helper, peripheral) ->
            helper.assertTrue(((PlayerDetectorPeripheral) peripheral).getOnlinePlayers() != null, "getOnlinePlayers()"));
        add("chatty_pocket", "chat_box", (helper, peripheral) ->
            helper.assertValueEqual(LuaResults.value(helper, "sendMessage", call(helper, () -> ((ChatBoxPeripheral) peripheral).sendMessage("hello from a pocket", Optional.empty()))), true, "sendMessage()"));

        add("distance_pocket", "distance_detector", (helper, peripheral) -> {
            helper.setBlock(HOLDER.south(3), Blocks.STONE);
            double distance = ((DistanceDetectorPeripheral) peripheral).calculateDistance();
            helper.assertTrue(distance > 2 && distance < 3, "calculateDistance() to a block 2.5 blocks away, was " + distance);
        });
        add("inventory_manager_pocket", "inventory_manager", (helper, peripheral) ->
            helper.assertTrue(((InventoryManagerPeripheral) peripheral).getOwnerPlayer() != null, "the manager should belong to the player who holds the pocket computer"));

        TestRegistry.add("pocket_position_at_negative_coordinates", 20, PocketUpgradeTests::negativeCoordinates);
    }

    /**
     * The block a pocket computer is in is the block that contains its position, also at negative coordinates where
     * rounding towards zero would give the neighbouring block.
     */
    private static void negativeCoordinates(GameTestHelper helper) {
        TestPocket pocket = new TestPocket(helper, new Vec3(-3.5, 64.2, -7.25));
        helper.assertValueEqual(PocketPeripheralOwner.of(pocket).getPos(), new BlockPos(-4, 64, -8), "block position of a pocket computer at (-3.5, 64.2, -7.25)");
        helper.succeed();
    }

    private static void add(String upgrade, String type, BiConsumer<GameTestHelper, IPeripheral> check) {
        TestRegistry.add("pocket_upgrade_" + upgrade, 20, helper -> {
            Vec3 position = Vec3.atBottomCenterOf(helper.absolutePos(HOLDER));
            TestPocket pocket = new TestPocket(helper, position);
            ResourceKey<IPocketUpgrade> key = ResourceKey.create(IPocketUpgrade.REGISTRY, Identifier.fromNamespaceAndPath("advancedperipherals", upgrade));
            pocket.setUpgrade(UpgradeData.ofDefault(helper.getLevel().registryAccess().lookupOrThrow(IPocketUpgrade.REGISTRY).getOrThrow(key)));
            IPeripheral peripheral = pocket.getUpgrade().upgrade().createPeripheral(pocket);
            helper.assertTrue(peripheral != null, "the " + upgrade + " upgrade should create a peripheral");
            helper.assertValueEqual(peripheral.getType(), type, "type of the " + upgrade + " peripheral");
            check.accept(helper, peripheral);
            helper.succeed();
        });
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

    /**
     * A pocket computer held by a mock player that is not on the server.
     */
    private static final class TestPocket implements IPocketAccess {

        private final GameTestHelper helper;
        private final Vec3 position;
        private final Player holder;
        private UpgradeData<IPocketUpgrade> upgrade;
        private DataComponentPatch upgradeData = DataComponentPatch.EMPTY;
        private int light = -1;
        private int colour = -1;

        TestPocket(GameTestHelper helper, Vec3 position) {
            this.helper = helper;
            this.position = position;
            this.holder = helper.makeMockPlayer(GameType.SURVIVAL);
            holder.setPos(position);
        }

        @Override
        public ServerLevel getLevel() {
            return helper.getLevel();
        }

        @Override
        public Vec3 getPosition() {
            return position;
        }

        @Override
        public Entity getEntity() {
            return holder;
        }

        @Override
        public boolean isActive() {
            return true;
        }

        @Override
        public int getColour() {
            return colour;
        }

        @Override
        public void setColour(int colour) {
            this.colour = colour;
        }

        @Override
        public int getLight() {
            return light;
        }

        @Override
        public void setLight(int light) {
            this.light = light;
        }

        @Override
        public UpgradeData<IPocketUpgrade> getUpgrade() {
            return upgrade;
        }

        @Override
        public void setUpgrade(UpgradeData<IPocketUpgrade> upgrade) {
            this.upgrade = upgrade;
        }

        @Override
        public DataComponentPatch getUpgradeData() {
            return upgradeData;
        }

        @Override
        public void setUpgradeData(DataComponentPatch data) {
            this.upgradeData = data;
        }

        @Override
        public void invalidatePeripheral() {
        }
    }
}
