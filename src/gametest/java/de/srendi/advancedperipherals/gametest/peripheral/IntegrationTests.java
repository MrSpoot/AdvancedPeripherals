package de.srendi.advancedperipherals.gametest.peripheral;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import dan200.computercraft.impl.Peripherals;
import de.srendi.advancedperipherals.common.addons.computercraft.integrations.BeaconIntegration;
import de.srendi.advancedperipherals.common.addons.computercraft.integrations.NoteBlockIntegration;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

/**
 * Tests for the integrations that turn blocks of vanilla into peripherals.
 */
public final class IntegrationTests {

    private static final BeaconIntegration BEACON = new BeaconIntegration();

    private IntegrationTests() {
    }

    public static void register() {
        TestRegistry.add("beacon_integration_reads_beacon", 120, IntegrationTests::beacon);
        TestRegistry.add("note_block_integration_changes_note", 20, IntegrationTests::noteBlock);
    }

    /**
     * A computer sees a beacon as a "beacon" peripheral that reports its pyramid level and effects.
     */
    private static void beacon(GameTestHelper helper) {
        BlockPos beaconPos = new BlockPos(4, 2, 4);
        for (BlockPos pos : BlockPos.betweenClosed(beaconPos.offset(-1, -1, -1), beaconPos.offset(1, -1, 1)))
            helper.setBlock(pos.immutable(), Blocks.IRON_BLOCK);
        helper.setBlock(beaconPos, Blocks.BEACON);
        BeaconBlockEntity beacon = helper.getBlockEntity(beaconPos, BeaconBlockEntity.class);
        beacon.primaryPower = MobEffects.SPEED;

        assertType(helper, genericPeripheral(helper, beaconPos), "beacon");
        helper.assertValueEqual(BEACON.getSecondaryEffect(beacon), "none", "getSecondaryEffect() without a secondary effect");
        helper.assertValueEqual(BEACON.getPrimaryEffect(beacon), "minecraft:speed", "getPrimaryEffect()");

        // The beacon checks its pyramid every 80 ticks
        helper.succeedWhen(() -> helper.assertValueEqual(BEACON.getLevel(beacon), 1, "getLevel() on a 3x3 pyramid"));
    }

    /**
     * A computer sees a note block as a "note_block" peripheral that can read and change its note.
     */
    private static void noteBlock(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, Blocks.NOTE_BLOCK);
        IPeripheral peripheral = helper.getLevel().getCapability(PeripheralCapability.get(), helper.absolutePos(pos), Direction.NORTH);
        helper.assertTrue(peripheral instanceof NoteBlockIntegration, "a note block should be a peripheral, was " + peripheral);
        NoteBlockIntegration noteBlock = (NoteBlockIntegration) peripheral;
        assertType(helper, noteBlock, "note_block");

        helper.assertValueEqual(noteBlock.getNote(), 0, "getNote() of a new note block");
        try {
            helper.assertValueEqual(noteBlock.changeNoteBy(12), 12, "changeNoteBy(12)");
        } catch (LuaException e) {
            throw helper.assertionException("changeNoteBy(12) threw " + e.getMessage());
        }
        helper.assertValueEqual(helper.getBlockState(pos).getValue(NoteBlock.NOTE), 12, "note of the block after changeNoteBy(12)");
        helper.assertValueEqual(noteBlock.changeNote(), 13, "changeNote() goes to the next note");
        helper.assertValueEqual(noteBlock.getNote(), 13, "getNote() after changeNote()");
        try {
            noteBlock.changeNoteBy(25);
            throw helper.assertionException("changeNoteBy(25) should throw");
        } catch (LuaException expected) {
            helper.assertValueEqual(noteBlock.getNote(), 13, "getNote() after a rejected note");
        }
        noteBlock.playNote();
        helper.succeed();
    }

    public static IPeripheral genericPeripheral(GameTestHelper helper, BlockPos pos) {
        BlockPos absolute = helper.absolutePos(pos);
        return Peripherals.getGenericPeripheral(helper.getLevel(), absolute, Direction.NORTH, helper.getLevel().getBlockEntity(absolute));
    }

    public static void assertType(GameTestHelper helper, IPeripheral peripheral, String type) {
        helper.assertTrue(peripheral != null, "the block should be a peripheral of type " + type);
        boolean hasType = type.equals(peripheral.getType()) || peripheral.getAdditionalTypes().contains(type);
        helper.assertTrue(hasType, "the peripheral should have the type " + type + ", has " + peripheral.getType() + " " + peripheral.getAdditionalTypes());
    }
}
