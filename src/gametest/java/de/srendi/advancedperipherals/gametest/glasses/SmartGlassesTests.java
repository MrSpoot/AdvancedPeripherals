package de.srendi.advancedperipherals.gametest.glasses;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.ObjectArguments;
import dan200.computercraft.core.computer.ComputerSide;
import dan200.computercraft.shared.ModRegistry;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.GeoScannerPeripheral;
import de.srendi.advancedperipherals.common.container.KeyboardContainer;
import de.srendi.advancedperipherals.common.container.SmartGlassesContainer;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.network.toclient.KeyboardMouseCapturePacket;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.setup.APDataComponents;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesItemHandler;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesMenuProvider;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesSlot;
import de.srendi.advancedperipherals.common.smartglasses.modules.ModulePeripheral;
import de.srendi.advancedperipherals.common.smartglasses.modules.keyboard.KeyboardModule;
import de.srendi.advancedperipherals.common.smartglasses.modules.nightvision.NightVisionModule;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestPlayers;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Map;

/**
 * Tests for the smart glasses, their modules except the overlay module, and the keyboard
 */
public final class SmartGlassesTests {

    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final int MODULE_SLOT = SmartGlassesSlot.MODULE_SLOT_OFFSET;

    private SmartGlassesTests() {
    }

    public static void register() {
        TestRegistry.addWithPlayers("glasses_equip_and_peripherals", 100, SmartGlassesTests::peripherals);
        TestRegistry.addWithPlayers("glasses_scan_from_eyes", 100, SmartGlassesTests::scanFromEyes);
        TestRegistry.addWithPlayers("glasses_slots", 100, SmartGlassesTests::slots);
        TestRegistry.addWithPlayers("glasses_item_capability", 100, SmartGlassesTests::itemCapability);
        TestRegistry.addWithPlayers("glasses_menu", 100, SmartGlassesTests::menu);
        TestRegistry.addWithPlayers("glasses_night_vision", 100, SmartGlassesTests::nightVision);
        TestRegistry.addWithPlayers("glasses_keyboard_module", 100, SmartGlassesTests::keyboardModule);
        TestRegistry.addWithPlayers("glasses_interface", 100, SmartGlassesTests::glassesInterface);
        TestRegistry.addWithPlayers("keyboard_bound_to_computer", 100, SmartGlassesTests::boundKeyboard);
    }

    private static void peripherals(GameTestHelper helper) {
        Glasses glasses = Glasses.wear(helper, POS, APBlocks.GEO_SCANNER.get());
        helper.assertTrue(glasses.api().isEquipped(), "isEquipped()");
        helper.assertValueEqual(glasses.api().getOwner().get("name"), "minecraft:player", "name getOwner() returns");
        helper.assertValueEqual(glasses.computer().getPeripheral(ComputerSide.TOP).getType(), "geo_scanner", "peripheral on the top side");
        helper.assertValueEqual(glasses.computer().getPeripheral(ComputerSide.BACK).getType(), ModulePeripheral.PERIPHERAL_TYPE, "peripheral on the back side");

        ItemStack worn = Glasses.stack(glasses.player());
        helper.assertTrue(worn.has(ModRegistry.DataComponents.COMPUTER_ID.get()), "the glasses should keep the id of their computer");
        helper.assertFalse(worn.isDamageableItem(), "the glasses should not be damageable, they would break with their computer");

        glasses.player().setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        helper.assertFalse(glasses.api().isEquipped(), "isEquipped() after taking the glasses off");
        helper.succeed();
    }

    private static void scanFromEyes(GameTestHelper helper) throws LuaException {
        Glasses glasses = Glasses.wear(helper, POS, APBlocks.GEO_SCANNER.get());
        BlockPos orePos = POS.offset(1, 0, 1);
        helper.setBlock(orePos, Blocks.DIAMOND_ORE);
        GeoScannerPeripheral scanner = (GeoScannerPeripheral) glasses.computer().getPeripheral(ComputerSide.TOP);

        Map<Object, Object> ore = LuaResults.list(helper, "scanBlocks", scanner.scanBlocks(new ObjectArguments(3))).stream()
            .map(block -> LuaResults.table(helper, "scanBlocks", block))
            .filter(block -> "minecraft:diamond_ore".equals(block.get("name")))
            .findFirst()
            .orElseThrow(() -> helper.assertionException("the scan should find the diamond ore"));
        Vec3 expected = helper.absolutePos(orePos).getCenter().subtract(glasses.player().getEyePosition());
        Vec3 found = new Vec3((double) ore.get("x"), (double) ore.get("y"), (double) ore.get("z"));
        helper.assertTrue(found.distanceTo(expected) < 0.01, "the ore should be at " + expected + " relative to the eyes, but is at " + found);

        helper.assertTrue(scanner.getPeripheralOwner().getConnectedPeripheral(GeoScannerPeripheral.class) == scanner, "peripherals should find others on the same glasses");
        helper.succeed();
    }

    private static void slots(GameTestHelper helper) {
        Glasses glasses = Glasses.wear(helper, POS, APItems.OVERLAY_MODULE.get());
        SmartGlassesItemHandler handler = glasses.handler();
        helper.assertTrue(handler.getStackInSlot(MODULE_SLOT).is(APItems.OVERLAY_MODULE.get()), "the module should be in the first module slot");

        ItemStack hotkey = new ItemStack(APItems.HOTKEY_MODULE.get());
        helper.assertValueEqual(handler.insertItem(MODULE_SLOT, hotkey, false).getCount(), 1, "hotkey modules not fitting into a used slot");
        helper.assertTrue(handler.getStackInSlot(MODULE_SLOT).is(APItems.OVERLAY_MODULE.get()), "the installed module should stay");
        helper.assertFalse(handler.isItemValid(MODULE_SLOT + 1, new ItemStack(APItems.OVERLAY_MODULE.get())), "a second module of the same kind should be refused");
        helper.assertFalse(handler.isItemValid(0, hotkey), "a module should not fit into a peripheral slot");
        helper.assertFalse(handler.isItemValid(0, new ItemStack(Items.STONE)), "stone is no peripheral");

        handler.extractItem(MODULE_SLOT, 1, false);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(glasses.computer().getModuleBySlot(0) == null, "the module should be gone after taking it out");
            helper.assertTrue(glasses.handler().getStackInSlot(MODULE_SLOT).isEmpty(), "the slot should stay empty");
            helper.succeed();
        });
    }

    /**
     * Another mod changes the items of worn glasses through the item capability, the running computer must follow
     */
    private static void itemCapability(GameTestHelper helper) {
        Glasses glasses = Glasses.wear(helper, POS);
        ServerPlayer player = glasses.player();
        int headSlot = 39;
        helper.assertTrue(player.getInventory().getItem(headSlot).is(APItems.SMART_GLASSES.get()), "the glasses should be in slot " + headSlot);
        ResourceHandler<ItemResource> items = ItemAccess.forPlayerSlot(player, headSlot).getCapability(Capabilities.Item.ITEM);
        helper.assertTrue(items != null, "glasses should have an item capability");

        ItemResource module = ItemResource.of(APItems.NIGHT_VISION_MODULE.get());
        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertValueEqual(items.insert(MODULE_SLOT, module, 1, transaction), 1, "inserted modules");
        }
        helper.assertTrue(items.getResource(MODULE_SLOT).isEmpty(), "an insertion that is not committed should be undone");
        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertValueEqual(items.insert(MODULE_SLOT, ItemResource.of(Items.STONE), 1, transaction), 0, "inserted stone");
            helper.assertValueEqual(items.insert(MODULE_SLOT, module, 5, transaction), 1, "inserted modules");
            transaction.commit();
        }

        helper.startSequence()
            .thenExecuteAfter(3, () -> {
                helper.assertTrue(glasses.computer().getModule(NightVisionModule.class) != null, "the computer should load the inserted module");
                try (Transaction transaction = Transaction.openRoot()) {
                    helper.assertValueEqual(items.extract(MODULE_SLOT, module, 1, transaction), 1, "extracted modules");
                    transaction.commit();
                }
            })
            .thenExecuteAfter(3, () -> helper.assertTrue(glasses.computer().getModule(NightVisionModule.class) == null, "the computer should unload the extracted module"))
            .thenSucceed();
    }

    private static void menu(GameTestHelper helper) {
        Glasses glasses = Glasses.wear(helper, POS);
        ServerPlayer player = glasses.player();
        player.getInventory().setItem(9, new ItemStack(APItems.OVERLAY_MODULE.get()));
        SmartGlassesContainer menu = (SmartGlassesContainer) new SmartGlassesMenuProvider(glasses.computer(), Glasses.stack(player), glasses.handler())
            .createMenu(1, player.getInventory(), player);

        helper.assertTrue(menu.stillValid(player), "the menu of worn glasses should be valid");
        int slot = 9;
        helper.assertTrue(menu.getSlot(slot).getItem().is(APItems.OVERLAY_MODULE.get()), "slot " + slot + " should be the first inventory slot");
        menu.slots.stream().filter(SmartGlassesSlot.class::isInstance).forEach(s -> ((SmartGlassesSlot) s).setActiveSlotType(((SmartGlassesSlot) s).slotType));
        menu.quickMoveStack(player, slot);
        helper.assertTrue(glasses.handler().getStackInSlot(MODULE_SLOT).is(APItems.OVERLAY_MODULE.get()), "shift click should install the module");
        helper.assertTrue(player.getInventory().getItem(9).isEmpty(), "the module should leave the inventory");
        helper.succeed();
    }

    private static void nightVision(GameTestHelper helper) {
        Glasses glasses = Glasses.wear(helper, POS, APItems.NIGHT_VISION_MODULE.get());
        glasses.computer().turnOn();
        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(glasses.player().hasEffect(MobEffects.NIGHT_VISION), "the player should get night vision"))
            .thenExecute(() -> glasses.computer().getModule(NightVisionModule.class).enableNightVision(false))
            .thenWaitUntil(() -> helper.assertFalse(glasses.player().hasEffect(MobEffects.NIGHT_VISION), "night vision should go away when a program disables it"))
            .thenSucceed();
    }

    private static void keyboardModule(GameTestHelper helper) throws LuaException {
        Glasses glasses = Glasses.wear(helper, POS, APItems.KEYBOARD.get());
        ServerPlayer player = glasses.player();
        ModulePeripheral modules = (ModulePeripheral) glasses.computer().getPeripheral(ComputerSide.BACK);
        helper.assertTrue(modules.hasModule("advancedperipherals:keyboard"), "hasModule(advancedperipherals:keyboard)");
        Object functions = modules.getModule(new TestComputer(), "advancedperipherals:keyboard");
        Glasses.call(functions, "setCaptureMouse", true);
        Glasses.call(functions, "setHandlingInteraction", 1, true);
        helper.assertValueEqual(Glasses.call(functions, "isHandlingInteraction", 1).getResult()[0], true, "isHandlingInteraction(1)");

        KeyboardModule keyboard = glasses.computer().getModule(KeyboardModule.class);
        keyboard.openKeyboard(glasses.computer().getSmartGlassesModuleAccess());
        helper.assertTrue(player.containerMenu instanceof KeyboardContainer, "the keyboard should open");
        helper.assertTrue(keyboard.isCapturingKeys(), "the module should capture keys");

        helper.runAfterDelay(3, () -> {
            helper.assertFalse(TestPlayers.payloads(player, KeyboardMouseCapturePacket.class).isEmpty(), "the client should be told to capture the mouse");
            helper.assertValueEqual(
                SmartGlassesItem.getModuleData(Glasses.stack(player), KeyboardModule.ID, APDataComponents.HANDLING_INTERACTION_BUTTONS.get(), (byte) 0),
                (byte) 1,
                "handled buttons saved on the glasses, which the client reads"
            );
            player.closeContainer();
            helper.assertFalse(keyboard.isCapturingKeys(), "closing the keyboard should stop capturing keys");
            helper.succeed();
        });
    }

    private static void glassesInterface(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper, POS);
        ItemStack item = new ItemStack(APItems.SMART_GLASSES_INTERFACE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, item);
        helper.assertValueEqual(item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND), InteractionResult.FAIL, "result without glasses");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(APItems.SMART_GLASSES_NETHERITE.get()));
        helper.assertTrue(item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "the interface should work with glasses");
        helper.assertTrue(player.containerMenu instanceof SmartGlassesContainer, "the interface should open the glasses");
        helper.succeed();
    }

    private static void boundKeyboard(GameTestHelper helper) {
        BlockPos computerPos = POS.east();
        helper.setBlock(computerPos, ModRegistry.Blocks.COMPUTER_ADVANCED.get());
        dan200.computercraft.shared.computer.blocks.ComputerBlockEntity computer =
            helper.getBlockEntity(computerPos, dan200.computercraft.shared.computer.blocks.ComputerBlockEntity.class);
        computer.createServerComputer().turnOn();
        ServerPlayer player = TestPlayers.create(helper, POS);
        ItemStack keyboard = new ItemStack(APItems.KEYBOARD.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, keyboard);

        helper.assertFalse(keyboard.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "a keyboard that is not bound should do nothing");
        keyboard.set(APDataComponents.BINDING_COMPUTER.get(), computer.getComputerID());
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(keyboard.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "the bound keyboard should work, messages: " + TestPlayers.messages(player));
            helper.assertTrue(player.containerMenu instanceof KeyboardContainer, "the bound keyboard should open");
            helper.assertValueEqual(((KeyboardContainer) player.containerMenu).getComputer().getID(), computer.getComputerID(), "computer the keyboard controls");
            helper.succeed();
        });
    }
}
