package de.srendi.advancedperipherals.gametest.peripheral;

import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.ChatBoxPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.InventoryManagerPeripheral;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.PlayerDetectorPeripheral;
import de.srendi.advancedperipherals.common.blocks.blockentities.InventoryManagerEntity;
import de.srendi.advancedperipherals.common.container.InventoryManagerContainer;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.util.inventory.PlayerStorageItemWrapper;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestPlayers;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ServerChatEvent;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tests for the peripherals that work with players: chat box, player detector and inventory manager.
 */
public final class PlayerPeripheralTests {

    private static final BlockPos PERIPHERAL = new BlockPos(2, 1, 2);

    private PlayerPeripheralTests() {
    }

    public static void register() {
        TestRegistry.addWithPlayers("chat_box_sends_messages", 20, PlayerPeripheralTests::chatBoxSends);
        TestRegistry.addWithPlayers("chat_box_receives_chat", 40, PlayerPeripheralTests::chatBoxReceives);
        TestRegistry.addWithPlayers("player_detector_finds_players", 20, PlayerPeripheralTests::playerDetector);
        TestRegistry.addWithPlayers("inventory_manager_moves_items", 20, PlayerPeripheralTests::inventoryManager);
        TestRegistry.addWithPlayers("inventory_manager_armor_and_offhand", 20, PlayerPeripheralTests::armorAndOffhand);
        TestRegistry.addWithPlayers("inventory_manager_storage_item", 20, PlayerPeripheralTests::storageItem);
        TestRegistry.add("inventory_manager_menu", 20, PlayerPeripheralTests::inventoryManagerMenu);
    }

    /**
     * A message for a player reaches that player with the prefix.
     * The chat box has a cooldown between messages.
     */
    private static void chatBoxSends(GameTestHelper helper) {
        ChatBoxPeripheral chatBox = BlockPeripheralTests.place(helper, APBlocks.CHAT_BOX.get(), ChatBoxPeripheral.class);
        ServerPlayer near = TestPlayers.create(helper, PERIPHERAL.east(2));

        Object sent = LuaResults.value(helper, "sendMessage", BlockPeripheralTests.call(helper, () -> chatBox.sendMessage("hello player", Optional.of(Map.of("player", near.getGameProfile().name(), "prefix", "AP")))));
        helper.assertValueEqual(sent, true, "sendMessage() to a player");
        helper.assertTrue(received(near, "hello player"), "the player should get the message, got " + TestPlayers.messages(near));
        helper.assertTrue(received(near, "AP"), "the message should have the prefix, got " + TestPlayers.messages(near));

        // The cooldown applies to the next message
        Object[] again = BlockPeripheralTests.call(helper, () -> chatBox.sendMessage("too fast", Optional.empty())).getResult();
        helper.assertTrue(again.length > 1 && again[1] != null, "a second message right away should fail because of the cooldown");
        helper.assertFalse(received(near, "too fast"), "a message on cooldown should not be sent");

        helper.succeed();
    }

    /**
     * Chat from players reaches the computers attached to the chat box as "chat" events. Messages starting with $ are
     * hidden from the chat and reported as hidden.
     */
    private static void chatBoxReceives(GameTestHelper helper) {
        ChatBoxPeripheral chatBox = BlockPeripheralTests.place(helper, APBlocks.CHAT_BOX.get(), ChatBoxPeripheral.class);
        TestComputer computer = new TestComputer();
        chatBox.attach(computer);
        ServerPlayer player = TestPlayers.create(helper, PERIPHERAL.east(2));
        String name = player.getGameProfile().name();

        ServerChatEvent visible = new ServerChatEvent(player, "visible message", Component.literal("visible message"));
        NeoForge.EVENT_BUS.post(visible);
        ServerChatEvent hidden = new ServerChatEvent(player, "$hidden message", Component.literal("$hidden message"));
        NeoForge.EVENT_BUS.post(hidden);
        helper.assertFalse(visible.isCanceled(), "a normal message should stay in the chat");
        helper.assertTrue(hidden.isCanceled(), "a message starting with $ should be hidden from the chat");

        helper.startSequence()
            .thenWaitUntil(() -> {
                List<TestComputer.Event> chats = computer.events().stream().filter(event -> event.name().equals("chat") && name.equals(event.arguments()[1])).toList();
                helper.assertValueEqual(chats.size(), 2, "chat events from the player");
                helper.assertValueEqual(chats.get(0).arguments()[2], "visible message", "message of the first chat event");
                helper.assertValueEqual(chats.get(0).arguments()[3], false, "isHidden of the first chat event");
                helper.assertValueEqual(chats.get(1).arguments()[2], "hidden message", "message of the hidden chat event");
                helper.assertValueEqual(chats.get(1).arguments()[3], true, "isHidden of the hidden chat event");
            })
            .thenExecute(() -> chatBox.detach(computer))
            .thenSucceed();
    }

    /**
     * The player detector finds players by range, box and coordinates, and reports their position.
     */
    private static void playerDetector(GameTestHelper helper) {
        PlayerDetectorPeripheral detector = BlockPeripheralTests.place(helper, APBlocks.PLAYER_DETECTOR.get(), PlayerDetectorPeripheral.class);
        ServerPlayer player = TestPlayers.create(helper, PERIPHERAL.east(4));
        String name = player.getGameProfile().name();

        helper.assertTrue(List.of(detector.getOnlinePlayers()).contains(name), "getOnlinePlayers() should list the player");
        helper.assertTrue(detector.getPlayersInRange(6).contains(name), "getPlayersInRange(6) should find the player 4 blocks away");
        helper.assertFalse(detector.getPlayersInRange(2).contains(name), "getPlayersInRange(2) should not find the player 4 blocks away");
        helper.assertTrue(detector.isPlayerInRange(6, name), "isPlayerInRange(6)");
        helper.assertFalse(detector.isPlayerInRange(2, name), "isPlayerInRange(2)");
        helper.assertTrue(detector.isPlayerInCubic(6, 3, 3, name), "isPlayerInCubic(6, 3, 3)");
        helper.assertFalse(detector.isPlayerInCubic(2, 3, 3, name), "isPlayerInCubic(2, 3, 3)");

        Map<String, Object> pos = BlockPeripheralTests.lua(helper, () -> detector.getPlayerLua(name, Optional.empty()));
        helper.assertTrue(pos != null, "getPlayer should find the player");
        BlockPos absolute = helper.absolutePos(PERIPHERAL.east(4));
        helper.assertValueEqual(Mth.floor(((Number) pos.get("x")).doubleValue()), absolute.getX(), "getPlayer().x");
        helper.assertValueEqual(Mth.floor(((Number) pos.get("y")).doubleValue()), absolute.getY(), "getPlayer().y");
        helper.assertValueEqual(Mth.floor(((Number) pos.get("z")).doubleValue()), absolute.getZ(), "getPlayer().z");

        helper.succeed();
    }

    /**
     * A memory card bound to a player connects the inventory manager to that player. Items can be moved between
     * the player and a chest next to the manager, and the binding survives a save and load.
     */
    private static void inventoryManager(GameTestHelper helper) {
        InventoryManagerPeripheral manager = BlockPeripheralTests.place(helper, APBlocks.INVENTORY_MANAGER.get(), InventoryManagerPeripheral.class);
        TestComputer computer = new TestComputer();
        BlockPos chestPos = PERIPHERAL.east();
        helper.setBlock(chestPos, net.minecraft.world.level.block.Blocks.CHEST);
        ChestBlockEntity chest = helper.getBlockEntity(chestPos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 10));

        ServerPlayer player = TestPlayers.create(helper, PERIPHERAL.south(2));
        String name = player.getGameProfile().name();

        bind(helper, player);

        helper.assertValueEqual(BlockPeripheralTests.call(helper, manager::getOwner).getResult()[1], name, "name getOwner() returns");

        Object added = LuaResults.value(helper, "importItem", BlockPeripheralTests.call(helper, () -> manager.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:diamond", "count", 4)))));
        helper.assertValueEqual(((Number) added).intValue(), 4, "items importItem moved");
        helper.assertValueEqual(player.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND), 4, "diamonds in the player inventory");
        helper.assertValueEqual(chest.getItem(0).getCount(), 6, "diamonds left in the chest");

        Map<Integer, ?> items = BlockPeripheralTests.lua(helper, manager::list);
        helper.assertValueEqual(items.size(), 1, "list() should have the diamonds");

        Object removed = LuaResults.value(helper, "exportItem", BlockPeripheralTests.call(helper, () -> manager.exportItem(computer, "@east", Optional.of(Map.of("name", "minecraft:diamond", "count", 3)))));
        helper.assertValueEqual(((Number) removed).intValue(), 3, "items exportItem moved");
        helper.assertValueEqual(player.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND), 1, "diamonds left with the player");

        InventoryManagerEntity reloaded = (InventoryManagerEntity) Persistence.reload(helper, PERIPHERAL);
        helper.assertValueEqual(reloaded.getOwnerUUID(), player.getUUID(), "owner after a save and load");

        helper.succeed();
    }

    /**
     * Armor (slots 37 to 40) and the offhand (slot 41) can be filled and emptied, an item that does not fit a slot
     * stays in the chest, and without a target slot a player with a full inventory gets the item into the offhand.
     */
    private static void armorAndOffhand(GameTestHelper helper) {
        InventoryManagerPeripheral manager = BlockPeripheralTests.place(helper, APBlocks.INVENTORY_MANAGER.get(), InventoryManagerPeripheral.class);
        TestComputer computer = new TestComputer();
        BlockPos chestPos = PERIPHERAL.east();
        helper.setBlock(chestPos, net.minecraft.world.level.block.Blocks.CHEST);
        ChestBlockEntity chest = helper.getBlockEntity(chestPos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET));
        chest.setItem(1, new ItemStack(net.minecraft.world.item.Items.TORCH, 8));

        ServerPlayer player = TestPlayers.create(helper, PERIPHERAL.south(2));
        bind(helper, player);

        helper.assertValueEqual(move(helper, () -> manager.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:torch", "toSlot", 40)))), 0, "torches moved into the helmet slot");
        helper.assertValueEqual(chest.getItem(1).getCount(), 8, "torches left in the chest");

        helper.assertValueEqual(move(helper, () -> manager.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:diamond_helmet", "toSlot", 40)))), 1, "helmets put on");
        helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).is(net.minecraft.world.item.Items.DIAMOND_HELMET), "the player should wear the helmet");
        helper.assertTrue(BlockPeripheralTests.lua(helper, () -> manager.isWearing(4)), "isWearing(4) with a helmet");
        helper.assertValueEqual(move(helper, () -> manager.exportItem(computer, "@east", Optional.of(Map.of("name", "minecraft:diamond_helmet", "fromSlot", 40)))), 1, "helmets taken off");
        helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty(), "the helmet slot should be empty");

        helper.assertValueEqual(move(helper, () -> manager.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:torch", "toSlot", 41, "count", 5)))), 5, "torches put into the offhand");
        helper.assertValueEqual(player.getOffhandItem().getCount(), 5, "torches in the offhand");
        helper.assertValueEqual(move(helper, () -> manager.exportItem(computer, "@east", Optional.of(Map.of("name", "minecraft:torch", "fromSlot", 41)))), 5, "torches taken from the offhand");
        helper.assertTrue(player.getOffhandItem().isEmpty(), "the offhand should be empty");

        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++)
            player.getInventory().setItem(slot, new ItemStack(net.minecraft.world.item.Items.STONE, 64));
        helper.assertValueEqual(move(helper, () -> manager.importItem(computer, "@east", Optional.of(Map.of("name", "minecraft:torch", "count", 2)))), 2, "torches given to a player with a full inventory");
        helper.assertValueEqual(player.getOffhandItem().getCount(), 2, "torches in the offhand of the full player");

        helper.succeed();
    }

    /**
     * Items can be moved into and out of a shulker box in the player inventory, and the fluid of a bucket can be read.
     */
    private static void storageItem(GameTestHelper helper) {
        InventoryManagerPeripheral manager = BlockPeripheralTests.place(helper, APBlocks.INVENTORY_MANAGER.get(), InventoryManagerPeripheral.class);
        TestComputer computer = new TestComputer();
        manager.attach(computer);
        BlockPos chestPos = PERIPHERAL.east();
        helper.setBlock(chestPos, net.minecraft.world.level.block.Blocks.CHEST);
        ChestBlockEntity chest = helper.getBlockEntity(chestPos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 10));
        ServerPlayer player = TestPlayers.create(helper, PERIPHERAL.south(2));
        bind(helper, player);
        player.getInventory().setItem(2, new ItemStack(net.minecraft.world.item.Items.SHULKER_BOX));
        player.getInventory().setItem(3, new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));

        PlayerStorageItemWrapper box = BlockPeripheralTests.lua(helper, () -> manager.wrapStorageItem(computer, 3));
        helper.assertTrue(box != null, "wrapStorageItem() of a shulker box");
        helper.assertValueEqual(move(helper, () -> box.importItem("@east", Optional.of(Map.of("name", "minecraft:diamond", "count", 7)))), 7, "diamonds moved into the box");
        helper.assertValueEqual(chest.getItem(0).getCount(), 3, "diamonds left in the chest");
        ItemContainerContents contents = player.getInventory().getItem(2).get(DataComponents.CONTAINER);
        helper.assertValueEqual(contents.copyOne().getCount(), 7, "diamonds in the box of the player");
        helper.assertValueEqual(move(helper, () -> box.exportItem("@east", Optional.of(Map.of("name", "minecraft:diamond", "count", 2)))), 2, "diamonds moved out of the box");
        helper.assertValueEqual(chest.getItem(0).getCount(), 5, "diamonds in the chest afterwards");

        PlayerStorageItemWrapper bucket = BlockPeripheralTests.lua(helper, () -> manager.wrapStorageItem(computer, 4));
        Map<Integer, ?> tanks = BlockPeripheralTests.lua(helper, bucket::tanks);
        helper.assertValueEqual(LuaResults.table(helper, "tanks", tanks.get(1)).get("name"), "minecraft:water", "fluid in the bucket");
        helper.succeed();
    }

    /**
     * The menu has the 36 player slots in vanilla order plus the card slot, and shift clicking moves a memory card in.
     */
    private static void inventoryManagerMenu(GameTestHelper helper) {
        BlockPeripheralTests.place(helper, APBlocks.INVENTORY_MANAGER.get(), InventoryManagerPeripheral.class);
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(0, new ItemStack(net.minecraft.world.item.Items.STICK));
        player.getInventory().setItem(9, new ItemStack(APItems.MEMORY_CARD.get()));

        InventoryManagerContainer menu = new InventoryManagerContainer(0, player.getInventory(), helper.absolutePos(PERIPHERAL), helper.getLevel());
        helper.assertValueEqual(menu.slots.size(), 37, "number of slots");
        helper.assertTrue(menu.getSlot(0).getItem().is(APItems.MEMORY_CARD.get()), "the first menu slot should be inventory slot 9");
        helper.assertTrue(menu.getSlot(27).getItem().is(net.minecraft.world.item.Items.STICK), "menu slot 27 should be the first hotbar slot");

        menu.quickMoveStack(player, 0);
        helper.assertTrue(helper.getBlockEntity(PERIPHERAL, InventoryManagerEntity.class).getItem(0).is(APItems.MEMORY_CARD.get()), "the card should be in the manager");
        helper.assertTrue(player.getInventory().getItem(9).isEmpty(), "the card should have left the player inventory");

        helper.succeed();
    }

    private static boolean received(ServerPlayer player, String text) {
        return TestPlayers.messages(player).stream().anyMatch(message -> message.contains(text));
    }

    private static void bind(GameTestHelper helper, ServerPlayer player) {
        // Bind the card like a player does, by using it
        ItemStack card = new ItemStack(APItems.MEMORY_CARD.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, card);
        card.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.getBlockEntity(PERIPHERAL, InventoryManagerEntity.class).setItem(0, card);
    }

    private static int move(GameTestHelper helper, BlockPeripheralTests.LuaCall call) {
        return ((Number) LuaResults.value(helper, "move", BlockPeripheralTests.call(helper, call))).intValue();
    }
}
