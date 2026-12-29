package de.srendi.advancedperipherals.gametest.dimstorage;

import com.mojang.authlib.GameProfile;
import de.srendi.advancedperipherals.common.addons.dimstorage.DimChestIntegration;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import de.srendi.advancedperipherals.gametest.peripheral.IntegrationTests;
import edivad.dimstorage.api.Frequency;
import edivad.dimstorage.blockentity.BlockEntityDimChest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

import java.util.Optional;
import java.util.UUID;

/**
 * Tests for the DimStorage integration.
 */
public final class DimStorageTests {

    private static final BlockPos POS = new BlockPos(4, 1, 4);

    private DimStorageTests() {
    }

    public static void register() {
        TestRegistry.add("dimstorage_public_chest_changes_channel", 20, DimStorageTests::publicChest);
        TestRegistry.add("dimstorage_owned_chest_keeps_channel", 20, DimStorageTests::ownedChest);
    }

    /**
     * A computer sees a dimensional chest as a "dim_chest" peripheral and can change the channel of a public one.
     */
    private static void publicChest(GameTestHelper helper) {
        BlockEntityDimChest chest = placeChest(helper);
        DimChestIntegration integration = new DimChestIntegration();
        IntegrationTests.assertType(helper, IntegrationTests.genericPeripheral(helper, POS), "dim_chest");

        chest.setFrequency(new Frequency(5));
        helper.assertFalse(integration.hasOwner(chest), "hasOwner() of a public chest");
        helper.assertValueEqual(integration.getOwner(chest), "public", "getOwner() of a public chest");
        helper.assertTrue(integration.getOwnerUUID(chest) == null, "getOwnerUUID() of a public chest should be nil");
        helper.assertValueEqual(integration.getChannel(chest), 5, "getChannel()");

        helper.assertTrue(integration.setChannel(chest, 42), "setChannel() on a public chest");
        helper.assertValueEqual(integration.getChannel(chest), 42, "getChannel() after setChannel(42)");
        helper.succeed();
    }

    /**
     * The channel of a chest that belongs to a player can't be changed by a computer.
     */
    private static void ownedChest(GameTestHelper helper) {
        BlockEntityDimChest chest = placeChest(helper);
        DimChestIntegration integration = new DimChestIntegration();
        GameProfile owner = new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000001"), "Owner");

        chest.setFrequency(new Frequency(Optional.of(owner), 5));
        helper.assertTrue(integration.hasOwner(chest), "hasOwner() of an owned chest");
        helper.assertValueEqual(integration.getOwner(chest), "Owner", "getOwner()");
        helper.assertValueEqual(integration.getOwnerUUID(chest), owner.id().toString(), "getOwnerUUID()");
        helper.assertFalse(integration.setChannel(chest, 42), "setChannel() on an owned chest");
        helper.assertValueEqual(integration.getChannel(chest), 5, "getChannel() after a refused setChannel()");
        helper.succeed();
    }

    private static BlockEntityDimChest placeChest(GameTestHelper helper) {
        helper.setBlock(POS, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("dimstorage", "dimensional_chest")));
        return helper.getBlockEntity(POS, BlockEntityDimChest.class);
    }
}
