package de.srendi.advancedperipherals.gametest.glasses;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.ObjectArguments;
import de.srendi.advancedperipherals.common.entity.SmartChestHand;
import de.srendi.advancedperipherals.common.items.SmartChestplateItem;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.smartchestplate.SmartChestplateItemHandler;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesAPI;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tests for the smart chestplate and its hands, which the smart glasses control. The hands reach 0.8 blocks and look in
 * the direction set with smartHandMove, yaw 0 is south.
 */
public final class SmartChestplateTests {

    private static final BlockPos POS = new BlockPos(3, 1, 3);
    // Moves the hand from the eyes of the player to the middle of the block south of the feet
    private static final Map<String, Object> TO_SOUTH = Map.of("x", 0, "y", -1.1, "z", 0.4, "yaw", 0, "pitch", 0);

    private SmartChestplateTests() {
    }

    public static void register() {
        TestRegistry.addWithPlayers("chestplate_storage", 100, SmartChestplateTests::storage);
        TestRegistry.addWithPlayers("chestplate_hand_follows_player", 100, SmartChestplateTests::handPosition);
        TestRegistry.addWithPlayers("chestplate_hand_items", 100, SmartChestplateTests::handItems);
        TestRegistry.addWithPlayers("chestplate_hand_digs", 200, SmartChestplateTests::dig);
        TestRegistry.addWithPlayers("chestplate_hand_uses", 100, SmartChestplateTests::use);
        TestRegistry.addWithPlayers("chestplate_hand_attacks", 100, SmartChestplateTests::attack);
    }

    private static Glasses wear(GameTestHelper helper, ItemStack... held) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS.south().below(), Blocks.STONE);
        Glasses glasses = Glasses.wear(helper, POS);
        ItemStack chestplate = new ItemStack(APItems.SMART_CHESTPLATE.get());
        for (int i = 0; i < held.length; i++)
            new SmartChestplateItemHandler(chestplate).setStackInSlot(i, held[i]);
        glasses.player().setItemSlot(EquipmentSlot.CHEST, chestplate);
        return glasses;
    }

    private static ItemStack held(Glasses glasses, int index) {
        return new SmartChestplateItemHandler(SmartChestplateItem.getEquipped(glasses.player())).getStackInSlot(index - 1);
    }

    private static void storage(GameTestHelper helper) throws LuaException {
        Glasses glasses = Glasses.wear(helper, POS);
        SmartGlassesAPI api = glasses.api();
        helper.assertValueEqual(api.pingSmartChest().getResult()[0], false, "pingSmartChest() without a chestplate");
        glasses.player().setItemSlot(EquipmentSlot.CHEST, new ItemStack(APItems.SMART_CHESTPLATE.get()));
        helper.assertValueEqual(List.of(api.pingSmartChest().getResult()), List.of(true, SmartChestplateItemHandler.SLOTS), "pingSmartChest()");

        glasses.player().getInventory().setItem(3, new ItemStack(Items.COBBLESTONE, 20));
        Optional<Map<?, ?>> filter = Optional.of(Map.of("name", "minecraft:cobblestone", "count", 12));
        helper.assertValueEqual(LuaResults.number(helper, "smartChestImportItem", api.smartChestImportItem(filter)), 12L, "items smartChestImportItem() moved");
        helper.assertValueEqual(held(glasses, 1).getCount(), 12, "cobblestone in the chestplate");
        helper.assertValueEqual(LuaResults.table(helper, "smartChestList", LuaResults.value(helper, "smartChestList", api.smartChestList())).size(), 1, "stacks smartChestList() lists");
        helper.assertValueEqual(LuaResults.number(helper, "smartChestExportItem", api.smartChestExportItem(Optional.empty())), 12L, "items smartChestExportItem() moved");
        helper.assertValueEqual(glasses.player().getInventory().countItem(Items.COBBLESTONE), 20, "cobblestone the player has");

        ResourceHandler<ItemResource> items = ItemAccess.forPlayerSlot(glasses.player(), 38).getCapability(Capabilities.Item.ITEM);
        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertValueEqual(items.insert(ItemResource.of(Items.DIRT), 70, transaction), 70, "dirt inserted through the item capability");
            helper.assertValueEqual(items.insert(ItemResource.of(APItems.SMART_CHESTPLATE.get()), 1, transaction), 0, "chestplates inserted into a chestplate");
            transaction.commit();
        }
        helper.assertValueEqual(held(glasses, 1).getCount() + held(glasses, 2).getCount(), 70, "dirt in the chestplate");
        helper.succeed();
    }

    private static void handPosition(GameTestHelper helper) throws LuaException {
        Glasses glasses = wear(helper, new ItemStack(Items.STICK));
        SmartGlassesAPI api = glasses.api();
        helper.assertValueEqual(api.smartHandMove(1, Map.of("x", 1, "y", 0, "z", 2)).getResult()[0], true, "smartHandMove()");
        helper.assertValueEqual(api.smartHandMove(9, Map.of()).getResult()[1], "HAND_DOES_NOT_EXISTS", "error for a hand that does not exist");

        helper.runAfterDelay(5, () -> {
            List<SmartChestHand> hands = glasses.player().getPassengers().stream().filter(SmartChestHand.class::isInstance).map(SmartChestHand.class::cast).toList();
            helper.assertValueEqual(hands.size(), SmartChestplateItemHandler.SLOTS, "hands of the player");
            SmartChestHand hand = hands.stream().filter(h -> h.getHoldingStack().is(Items.STICK)).findFirst().orElseThrow(() -> helper.assertionException("no hand holds the stick"));
            var offset = hand.position().subtract(glasses.player().getEyePosition());
            helper.assertTrue(offset.distanceTo(new net.minecraft.world.phys.Vec3(1, 0, 2)) < 0.01, "the hand should be at 1, 0, 2 from the eyes, is at " + offset);

            glasses.player().setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(hands.stream().allMatch(SmartChestHand::isRemoved), "the hands should disappear with the chestplate");
                helper.assertTrue(glasses.player().getPassengers().isEmpty(), "the player should have no passengers left");
                helper.succeed();
            });
        });
    }

    private static void handItems(GameTestHelper helper) throws LuaException {
        Glasses glasses = wear(helper, new ItemStack(Items.DIAMOND, 8));
        SmartGlassesAPI api = glasses.api();
        api.smartHandMove(1, TO_SOUTH);
        api.smartHandMove(2, TO_SOUTH);
        helper.runAfterDelay(3, () -> {
            helper.assertValueEqual(LuaResults.number(helper, "smartHandDropItem", api.smartHandDropItem(1, Optional.of(3))), 3L, "items smartHandDropItem() dropped");
            helper.assertValueEqual(held(glasses, 1).getCount(), 5, "diamonds left in the hand");
            helper.assertValueEqual(api.smartHandDropItem(1, Optional.empty()).getResult()[1], "ACTION_CONFLICT", "error of a second action in the same tick");
            try {
                helper.assertValueEqual(LuaResults.number(helper, "smartHandSuckItem", api.smartHandSuckItem(new ObjectArguments(2))), 3L, "items smartHandSuckItem() picked up");
            } catch (LuaException e) {
                throw helper.assertionException("smartHandSuckItem failed: " + e.getMessage());
            }
            helper.assertValueEqual(held(glasses, 2).getCount(), 3, "diamonds in the second hand");
            helper.succeed();
        });
    }

    private static void dig(GameTestHelper helper) throws LuaException {
        BlockPos target = POS.south();
        helper.setBlock(target, Blocks.DIRT);
        Glasses glasses = wear(helper, new ItemStack(Items.DIAMOND_SHOVEL));
        glasses.api().smartHandMove(1, TO_SOUTH);
        helper.onEachTick(() -> {
            if (helper.getTick() > 3 && helper.getBlockState(target).is(Blocks.DIRT)) {
                MethodResult result = call(helper, () -> glasses.api().smartHandDig(1, Optional.empty()));
                helper.assertTrue(result.getResult()[0] != null, "smartHandDig() should dig, returned " + Arrays.toString(result.getResult()));
            }
        });
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.AIR, target);
            helper.assertValueEqual(held(glasses, 1).getDamageValue(), 1, "damage of the shovel");
        });
    }

    private static void use(GameTestHelper helper) throws LuaException {
        BlockPos lever = POS.south();
        helper.setBlock(lever.below(), Blocks.STONE);
        helper.setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
        Glasses glasses = wear(helper);
        glasses.api().smartHandMove(1, Map.of("x", 0, "y", -1.4, "z", 0.5, "yaw", 0, "pitch", 0));
        helper.runAfterDelay(3, () -> {
            MethodResult result = call(helper, () -> glasses.api().smartHandUse(1, Optional.empty()));
            helper.assertValueEqual(List.of(result.getResult()), List.of(true, "SUCCESS"), "smartHandUse() on a lever");
            helper.assertBlockProperty(lever, LeverBlock.POWERED, true);
            helper.succeed();
        });
    }

    private static void attack(GameTestHelper helper) throws LuaException {
        Glasses glasses = wear(helper, new ItemStack(Items.DIAMOND_SWORD));
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, POS.south());
        glasses.api().smartHandMove(1, TO_SOUTH);
        helper.runAfterDelay(20, () -> {
            MethodResult result = call(helper, () -> glasses.api().smartHandAttack(1, Optional.empty()));
            helper.assertTrue(result.getResult()[0] != null, "smartHandAttack() should hit, returned " + Arrays.toString(result.getResult()));
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "the pig should be hurt");
            helper.assertTrue(pig.getLastHurtByPlayer() == glasses.player(), "the player should count as the attacker");
            helper.succeed();
        });
    }

    private static MethodResult call(GameTestHelper helper, LuaCall call) {
        try {
            return call.run();
        } catch (LuaException e) {
            throw helper.assertionException("unexpected Lua error: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface LuaCall {
        MethodResult run() throws LuaException;
    }
}
