package de.srendi.advancedperipherals.gametest.oritech;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.ObjectArguments;
import de.srendi.advancedperipherals.common.addons.oritech.AcceleratorIntegration;
import de.srendi.advancedperipherals.common.addons.oritech.DronePortIntegration;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import de.srendi.advancedperipherals.gametest.peripheral.IntegrationTests;
import de.srendi.advancedperipherals.gametest.peripheral.Persistence;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import rearth.oritech.block.blocks.accelerator.AcceleratorRingBlock;
import rearth.oritech.block.entity.accelerator.ParticleAcceleratorBlockEntity;
import rearth.oritech.block.entity.interaction.DronePortEntity;
import rearth.oritech.init.BlockContent;
import rearth.oritech.util.Geometry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for the integrations of the Oritech drone port and particle accelerator.
 */
public final class OritechLogisticsTests {

    // Drones only fly to ports at least 50 blocks away
    private static final BlockPos SENDER = new BlockPos(3, 1, 4);
    private static final BlockPos RECEIVER = new BlockPos(58, 1, 4);
    private static final BlockPos ACCELERATOR = new BlockPos(1, 1, 1);

    private static final DronePortIntegration DRONE_PORT = new DronePortIntegration();
    private static final AcceleratorIntegration ACCELERATOR_INTEGRATION = new AcceleratorIntegration();

    private OritechLogisticsTests() {
    }

    public static void register() {
        TestRegistry.addLong("oritech_drone_port_sets_target", 40, OritechLogisticsTests::setsTarget);
        TestRegistry.addLong("oritech_drone_port_sends_drones", 700, OritechLogisticsTests::sendsDrones);
        TestRegistry.add("oritech_accelerator_reports_particle", 100, OritechLogisticsTests::acceleratorParticle);
        TestRegistry.add("oritech_accelerator_follows_particle_in_ring", 600, OritechLogisticsTests::closedRing);
    }

    /**
     * A computer sets where the drones fly, invalid targets are rejected with Oritech's reason, and the target is
     * saved with the port.
     */
    private static void setsTarget(GameTestHelper helper) {
        DronePortEntity unbuilt = placePort(helper, SENDER, false);
        IntegrationTests.assertType(helper, IntegrationTests.genericPeripheral(helper, SENDER), "oritech_drone_port");
        helper.assertFalse(DRONE_PORT.isFormed(unbuilt), "isFormed() of a drone port without its cores");
        DronePortEntity sender = placePort(helper, SENDER, true);
        placePort(helper, RECEIVER, true);
        helper.assertTrue(DRONE_PORT.isFormed(sender), "isFormed() of a built drone port");
        helper.assertTrue(lua(helper, () -> DRONE_PORT.getTarget(sender)) == null, "getTarget() of a new port should be nil");
        // Also in the first 15 seconds of a world, where Oritech itself counts a new port as sending
        helper.assertFalse(lua(helper, () -> DRONE_PORT.isSending(sender)), "isSending() of a new port");

        // Oritech checks the distance first, then that the target is a drone port
        BlockPos near = new BlockPos(30, 1, 4);
        helper.setBlock(near, net.minecraft.world.level.block.Blocks.STONE);
        Object[] tooNear = setTarget(helper, sender, helper.absolutePos(near)).getResult();
        helper.assertValueEqual(tooNear[0], false, "setTarget() on a block 27 blocks away");
        helper.assertValueEqual(tooNear[1], "invalid_distance", "reason setTarget() on a block 27 blocks away failed");
        BlockPos stone = new BlockPos(62, 1, 8);
        helper.setBlock(stone, net.minecraft.world.level.block.Blocks.STONE);
        Object[] notPort = setTarget(helper, sender, helper.absolutePos(stone)).getResult();
        helper.assertValueEqual(notPort[0], false, "setTarget() on stone far away");
        helper.assertValueEqual(notPort[1], "target_invalid", "reason setTarget() on stone failed");

        BlockPos receiver = helper.absolutePos(RECEIVER);
        Object[] accepted = setTarget(helper, sender, receiver).getResult();
        helper.assertValueEqual(accepted[0], true, "setTarget() on a drone port 55 blocks away");
        helper.assertValueEqual(DRONE_PORT.getStatus(sender), "target_set", "getStatus() after setting the target");
        assertTarget(helper, sender, receiver);

        DronePortEntity reloaded = (DronePortEntity) Persistence.reload(helper, SENDER);
        assertTarget(helper, reloaded, receiver);
        helper.succeed();
    }

    /**
     * A port turned off by a computer keeps its items, and sends them once it's on again. The receiving port then
     * reports the delivery on its way.
     */
    private static void sendsDrones(GameTestHelper helper) {
        DronePortEntity sender = placePort(helper, SENDER, true);
        DronePortEntity receiver = placePort(helper, RECEIVER, true);
        helper.assertValueEqual(setTarget(helper, sender, helper.absolutePos(RECEIVER)).getResult()[0], true, "setTarget()");
        sender.getEnergyStorage().set(sender.getEnergyStorage().getCapacityAsLong());
        helper.assertTrue(DRONE_PORT.getFlightEnergy(sender) > 0, "getFlightEnergy() with a target");

        DRONE_PORT.setEnabled(sender, false);
        helper.assertFalse(DRONE_PORT.isEnabled(sender), "isEnabled() after setEnabled(false)");
        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertValueEqual(sender.inventory.insert(ItemResource.of(Items.DIAMOND), 5, transaction), 5, "diamonds inserted into the port");
            transaction.commit();
        }

        helper.startSequence()
            // Oritech doesn't send drones in the first 15 seconds of a world
            .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getGameTime() > 300, "waiting for the world to be 15 seconds old"))
            .thenExecute(() -> helper.assertFalse(lua(helper, () -> DRONE_PORT.isSending(sender)), "isSending() of a port that never sent"))
            // The port tries to send every second
            .thenIdle(45)
            .thenExecute(() -> {
                helper.assertFalse(lua(helper, () -> DRONE_PORT.isSending(sender)), "a port that is off should not send");
                helper.assertValueEqual(sender.inventory.getStacks().getFirst().getCount(), 5, "diamonds kept by a port that is off");
                helper.assertTrue(DRONE_PORT.getIncoming(receiver) == null, "nothing should be on its way while the sender is off");
                DRONE_PORT.setEnabled(sender, true);
                helper.assertTrue(DRONE_PORT.isEnabled(sender), "isEnabled() after setEnabled(true)");
            })
            .thenWaitUntil(() -> helper.assertTrue(lua(helper, () -> DRONE_PORT.isSending(sender)), "the port should send a drone once it's on"))
            .thenExecute(() -> {
                Map<String, Object> incoming = DRONE_PORT.getIncoming(receiver);
                helper.assertTrue(incoming != null, "getIncoming() of the receiving port should report the delivery");
                helper.assertValueEqual(incoming.get("items"), List.of(Map.of("name", "minecraft:diamond", "count", 5)), "items on their way");
                helper.assertTrue(((Number) incoming.get("arrivesIn")).longValue() > 0, "arrivesIn should be in the future, was " + incoming.get("arrivesIn"));
            })
            .thenSucceed();
    }

    /**
     * A particle that left the ring is reported as the last exited particle, with its speed, and no longer as the
     * running particle.
     */
    private static void acceleratorParticle(GameTestHelper helper) {
        helper.setBlock(ACCELERATOR, BlockContent.PARTICLE_ACCELERATOR.get());
        ParticleAcceleratorBlockEntity accelerator = helper.getBlockEntity(ACCELERATOR, ParticleAcceleratorBlockEntity.class);
        IntegrationTests.assertType(helper, IntegrationTests.genericPeripheral(helper, ACCELERATOR), "oritech_particle_accelerator");
        helper.assertFalse(lua(helper, () -> ACCELERATOR_INTEGRATION.isRunning(accelerator)), "isRunning() without a particle");
        helper.assertTrue(lua(helper, () -> ACCELERATOR_INTEGRATION.getLastExitedParticle(accelerator)) == null, "getLastExitedParticle() of a new accelerator");

        // The ring starts in front of the accelerator and runs to its right, a straight piece without end
        Direction facing = helper.getBlockState(ACCELERATOR).getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockPos start = new BlockPos(Geometry.offsetToWorldPosition(facing, new Vec3i(1, 0, 0), helper.absolutePos(ACCELERATOR)));
        Vec3i right = Geometry.getRight(facing);
        for (int i = 0; i < 4; i++)
            helper.getLevel().setBlockAndUpdate(start.offset(right.multiply(i)), BlockContent.ACCELERATOR_RING.get().defaultBlockState());

        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertValueEqual(accelerator.inventory.insert(0, ItemResource.of(Items.ENDER_PEARL), 1, transaction), 1, "ender pearl inserted into the accelerator");
            transaction.commit();
        }

        // The ring is open, so the particle leaves it in the tick it's injected
        helper.startSequence()
            .thenWaitUntil(() -> {
                Map<String, Object> exited = lua(helper, () -> ACCELERATOR_INTEGRATION.getLastExitedParticle(accelerator));
                helper.assertTrue(exited != null, "the ender pearl should be injected and leave the open ring");
                helper.assertTrue(((Number) exited.get("speed")).longValue() >= 1, "speed of the exited particle, was " + exited.get("speed"));
                helper.assertFalse(lua(helper, () -> ACCELERATOR_INTEGRATION.isRunning(accelerator)), "isRunning() after the particle left");
                helper.assertTrue(lua(helper, () -> ACCELERATOR_INTEGRATION.getParticle(accelerator)) == null, "getParticle() after the particle left");
            })
            .thenSucceed();
    }

    /**
     * In a closed ring the particle keeps running: getParticle reports it with its item and speed, and its position
     * and next gate follow it around the whole ring until it is back at the start.
     */
    private static void closedRing(GameTestHelper helper) {
        // The accelerator injects into the block behind it (south for the default facing), the particle moves west from
        // there and the ring turns north, so the ring goes around the accelerator: x 2 to 6, z 1 to 5
        BlockPos controllerPos = new BlockPos(4, 1, 4);
        helper.setBlock(controllerPos, BlockContent.PARTICLE_ACCELERATOR.get());
        ParticleAcceleratorBlockEntity accelerator = helper.getBlockEntity(controllerPos, ParticleAcceleratorBlockEntity.class);
        List<BlockPos> gates = buildClosedRing(helper, controllerPos);

        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertValueEqual(accelerator.inventory.insert(0, ItemResource.of(Items.ENDER_PEARL), 1, transaction), 1, "ender pearl inserted into the accelerator");
            transaction.commit();
        }

        Set<BlockPos> passedGates = new HashSet<>();
        Vec3[] firstPosition = new Vec3[1];
        helper.startSequence()
            .thenWaitUntil(() -> {
                Map<String, Object> particle = lua(helper, () -> ACCELERATOR_INTEGRATION.getParticle(accelerator));
                helper.assertTrue(particle != null, "the accelerator should inject the ender pearl into the ring");
                helper.assertTrue(lua(helper, () -> ACCELERATOR_INTEGRATION.isRunning(accelerator)), "isRunning() with a particle in the ring");
                helper.assertValueEqual(particle.get("item"), "minecraft:ender_pearl", "item of the particle");
                // Without motors the particle keeps the speed it's injected with
                helper.assertValueEqual(((Number) particle.get("speed")).longValue(), 1L, "speed of the particle");
                firstPosition[0] = positionOf(particle);
            })
            // Checked once, not waited for: right after injection the particle is between the first ring and the next
            // one (it needs 20 ticks per block), so it heads to the next one
            .thenExecute(() -> helper.assertValueEqual(gateOf(lua(helper, () -> ACCELERATOR_INTEGRATION.getParticle(accelerator))), gates.get(1), "nextGate right after injection"))
            .thenWaitUntil(() -> {
                Map<String, Object> particle = lua(helper, () -> ACCELERATOR_INTEGRATION.getParticle(accelerator));
                helper.assertTrue(particle != null, "the particle should stay in the closed ring, it left: "
                    + lua(helper, () -> ACCELERATOR_INTEGRATION.getLastExitedParticle(accelerator)));
                BlockPos gate = gateOf(particle);
                helper.assertTrue(gates.contains(gate), "nextGate should be a gate of the ring, was " + gate);
                passedGates.add(gate);
                helper.assertTrue(passedGates.containsAll(gates) && gate.equals(gates.get(1)),
                    "the particle should go around the whole ring, passed " + passedGates.size() + " of " + gates.size() + " gates");
            })
            .thenExecute(() -> {
                Map<String, Object> particle = lua(helper, () -> ACCELERATOR_INTEGRATION.getParticle(accelerator));
                helper.assertTrue(positionOf(particle).distanceTo(firstPosition[0]) < 2, "after one round the particle should be near where it started");
                helper.assertTrue(lua(helper, () -> ACCELERATOR_INTEGRATION.getLastExitedParticle(accelerator)) == null, "no particle should have left the closed ring");
            })
            .thenSucceed();
    }

    /**
     * Builds a square ring of accelerator rings, starting with the ring the accelerator injects into and running in
     * the direction it injects. Every side is a straight ring and a corner of two bent rings: the first bends the
     * particle by 45 degrees, the second takes it from the diagonal and bends it another 45 degrees.
     * <p>
     * The directions come from Oritech's {@link Geometry}, whose forward, left and right are not the vanilla ones.
     *
     * @return the absolute positions of the gates in the order the particle passes them, starting with the first ring
     */
    private static List<BlockPos> buildClosedRing(GameTestHelper helper, BlockPos controllerPos) {
        Direction facing = helper.getBlockState(controllerPos).getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockPos start = new BlockPos(Geometry.offsetToWorldPosition(facing, new Vec3i(1, 0, 0), helper.absolutePos(controllerPos)));
        Vec3i heading = Geometry.getRight(facing);

        List<BlockPos> gates = new ArrayList<>();
        BlockPos pos = start.subtract(heading);
        for (int side = 0; side < 4; side++) {
            pos = pos.offset(heading);
            placeRing(helper, pos, facingWithForward(heading), 0, gates);

            // First corner ring: the particle arrives at its back and leaves to its front and left
            pos = pos.offset(heading);
            Direction cornerFacing = facingWithForward(heading);
            Vec3i turn = Geometry.getLeft(cornerFacing);
            placeRing(helper, pos, cornerFacing, 1, gates);

            // Second corner ring: the particle arrives at its bent front and leaves at its back, in the turn direction
            BlockPos firstCorner = pos;
            pos = pos.offset(heading).offset(turn);
            Direction secondFacing = facingWithBackward(turn);
            int bent = pos.offset(Geometry.getForward(secondFacing)).offset(Geometry.getLeft(secondFacing)).equals(firstCorner) ? 1 : 2;
            helper.assertTrue(bent == 1 || pos.offset(Geometry.getForward(secondFacing)).offset(Geometry.getRight(secondFacing)).equals(firstCorner), "no bend of the second corner ring points back to the first");
            placeRing(helper, pos, secondFacing, bent, gates);
            heading = turn;
        }
        helper.assertValueEqual(pos.offset(heading), start, "the ring should close at the start");
        return gates;
    }

    private static Direction facingWithForward(Vec3i forward) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (Geometry.getForward(direction).equals(forward))
                return direction;
        }
        throw new IllegalStateException("No facing has the forward " + forward);
    }

    private static Direction facingWithBackward(Vec3i backward) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (Geometry.getBackward(direction).equals(backward))
                return direction;
        }
        throw new IllegalStateException("No facing has the backward " + backward);
    }

    private static void placeRing(GameTestHelper helper, BlockPos pos, Direction facing, int bent, List<BlockPos> gates) {
        BlockPos a = helper.absolutePos(BlockPos.ZERO);
        BlockPos b = helper.absolutePos(new BlockPos(8, 0, 8));
        boolean inside = pos.getX() >= Math.min(a.getX(), b.getX()) && pos.getX() <= Math.max(a.getX(), b.getX())
            && pos.getZ() >= Math.min(a.getZ(), b.getZ()) && pos.getZ() <= Math.max(a.getZ(), b.getZ());
        helper.assertTrue(inside, "the ring should fit in the test area, " + pos + " doesn't, area " + a + " to " + b);
        helper.getLevel().setBlockAndUpdate(pos, BlockContent.ACCELERATOR_RING.get().defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
            .setValue(AcceleratorRingBlock.BENT, bent));
        gates.add(pos);
    }

    private static BlockPos gateOf(Map<String, Object> particle) {
        Map<?, ?> gate = (Map<?, ?>) particle.get("nextGate");
        return new BlockPos((Integer) gate.get("x"), (Integer) gate.get("y"), (Integer) gate.get("z"));
    }

    private static Vec3 positionOf(Map<String, Object> particle) {
        return new Vec3(((Number) particle.get("x")).doubleValue(), ((Number) particle.get("y")).doubleValue(), ((Number) particle.get("z")).doubleValue());
    }

    private static DronePortEntity placePort(GameTestHelper helper, BlockPos pos, boolean build) {
        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof DronePortEntity))
            helper.setBlock(pos, BlockContent.DRONE_PORT.get());
        DronePortEntity port = helper.getBlockEntity(pos, DronePortEntity.class);
        if (build) {
            // What a player does: place the machine cores, then use the port
            BlockPos core;
            int placed = 0;
            while ((core = port.getNextMissingCore()) != null && placed++ < 64)
                helper.getLevel().setBlockAndUpdate(core, BlockContent.MACHINE_CORE_1.get().defaultBlockState());
            BlockState state = helper.getBlockState(pos);
            helper.assertTrue(port.initMultiblock(state), "the drone port at " + pos + " should be built");
        }
        return helper.getBlockEntity(pos, DronePortEntity.class);
    }

    private static MethodResult setTarget(GameTestHelper helper, DronePortEntity port, BlockPos target) {
        return lua(helper, () -> DRONE_PORT.setTarget(port, new ObjectArguments(target.getX(), target.getY(), target.getZ())));
    }

    private static void assertTarget(GameTestHelper helper, DronePortEntity port, BlockPos expected) {
        Map<String, Object> target = lua(helper, () -> DRONE_PORT.getTarget(port));
        helper.assertTrue(target != null, "getTarget() should report the target");
        helper.assertValueEqual(target.get("x"), expected.getX(), "getTarget().x");
        helper.assertValueEqual(target.get("y"), expected.getY(), "getTarget().y");
        helper.assertValueEqual(target.get("z"), expected.getZ(), "getTarget().z");
        helper.assertValueEqual(target.get("dimension"), "minecraft:overworld", "getTarget().dimension");
    }

    private static <T> T lua(GameTestHelper helper, LuaSupplier<T> call) {
        try {
            return call.get();
        } catch (LuaException e) {
            throw helper.assertionException("The peripheral threw a LuaException: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface LuaSupplier<T> {
        T get() throws LuaException;
    }
}
