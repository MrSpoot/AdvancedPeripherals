package de.srendi.advancedperipherals.gametest.peripheral;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.ObjectArguments;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.SmartRailPeripheral;
import de.srendi.advancedperipherals.common.blocks.blockentities.SmartRailBlockEntity;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.setup.CCEvents;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Tests for the smart rail with a minecart on a straight track along the z axis.
 */
public final class SmartRailTests {

    private static final BlockPos RAIL = new BlockPos(4, 1, 4);

    private SmartRailTests() {
    }

    public static void register() {
        TestRegistry.add("smart_rail_accelerates_cart", 100, SmartRailTests::accelerates);
        TestRegistry.add("smart_rail_stops_cart", 100, SmartRailTests::stops);
        TestRegistry.add("smart_rail_lets_cart_pass", 100, SmartRailTests::passes);
    }

    /**
     * The rail reports a cart that stands on it and pushes it away once the program sets a direction.
     */
    private static void accelerates(GameTestHelper helper) {
        SmartRailPeripheral rail = buildTrack(helper);
        TestComputer computer = new TestComputer();
        rail.attach(computer);
        AbstractMinecart cart = helper.spawn(EntityType.MINECART, RAIL);

        helper.startSequence()
            .thenWaitUntil(() -> {
                helper.assertTrue(rail.hasCarts(), "hasCarts() with a cart on the rail");
                helper.assertValueEqual(rail.getCarts().size(), 1, "number of carts getCarts() lists");
                helper.assertTrue(computer.hasEvent(CCEvents.CART_ATTACHED), "the computer should get the cart_attached event");
            })
            .thenExecute(() -> setState(helper, rail, "acc_pos"))
            .thenWaitUntil(() -> {
                helper.assertTrue(z(helper, cart) > RAIL.getZ() + 2, "the cart should roll towards positive z, is at " + z(helper, cart));
                helper.assertFalse(rail.hasCarts(), "hasCarts() after the cart left");
                helper.assertTrue(computer.hasEvent(CCEvents.CART_DETACHED), "the computer should get the cart_detached event");
            })
            .thenSucceed();
    }

    private static void stops(GameTestHelper helper) {
        SmartRailPeripheral rail = buildTrack(helper);
        AbstractMinecart cart = rollingCart(helper);
        helper.assertValueEqual(rail.getState().getResult()[0], "STOP", "getState() of a new rail");

        helper.runAfterDelay(60, () -> {
            helper.assertTrue(rail.hasCarts(), "the cart should stop on the rail, is at " + z(helper, cart));
            helper.assertTrue(cart.getDeltaMovement().horizontalDistance() < 0.01, "the cart should stand still");
            helper.succeed();
        });
    }

    private static void passes(GameTestHelper helper) {
        SmartRailPeripheral rail = buildTrack(helper);
        setState(helper, rail, "pass");
        AbstractMinecart cart = rollingCart(helper);
        helper.succeedWhen(() -> helper.assertTrue(z(helper, cart) > RAIL.getZ() + 2, "the cart should roll over the rail, is at " + z(helper, cart)));
    }

    private static AbstractMinecart rollingCart(GameTestHelper helper) {
        AbstractMinecart cart = helper.spawn(EntityType.MINECART, RAIL.north(2));
        cart.setDeltaMovement(new Vec3(0, 0, 0.3));
        return cart;
    }

    private static SmartRailPeripheral buildTrack(GameTestHelper helper) {
        for (int z = 1; z <= 8; z++) {
            BlockPos pos = new BlockPos(RAIL.getX(), RAIL.getY(), z);
            helper.setBlock(pos.below(), Blocks.STONE);
            helper.setBlock(pos, pos.equals(RAIL) ? APBlocks.SMART_RAIL.get() : Blocks.RAIL);
        }
        return helper.getBlockEntity(RAIL, SmartRailBlockEntity.class).getPeripheral();
    }

    private static double z(GameTestHelper helper, AbstractMinecart cart) {
        return cart.getZ() - helper.absolutePos(BlockPos.ZERO).getZ();
    }

    private static void setState(GameTestHelper helper, SmartRailPeripheral rail, String state) {
        try {
            rail.setState(new ObjectArguments(state));
        } catch (LuaException e) {
            throw helper.assertionException("setState(" + state + ") threw " + e.getMessage());
        }
    }
}
