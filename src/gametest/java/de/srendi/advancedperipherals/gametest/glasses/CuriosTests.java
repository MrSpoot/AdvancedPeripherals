package de.srendi.advancedperipherals.gametest.glasses;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.core.computer.ComputerSide;
import de.srendi.advancedperipherals.common.addons.curios.InventoryManagerCuriosPlugin;
import de.srendi.advancedperipherals.common.blocks.blockentities.InventoryManagerEntity;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.network.toclient.RenderableObjectClearPacket;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.setup.APDataComponents;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesComputer;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesItemHandler;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesSlot;
import de.srendi.advancedperipherals.common.smartglasses.modules.nightvision.NightVisionModule;
import de.srendi.advancedperipherals.common.util.inventory.PlayerStorageItemWrapper;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestPlayers;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.Map;
import java.util.Optional;

/**
 * Tests for smart glasses in the head slot of Curios and the Curios functions of the inventory manager
 */
public final class CuriosTests {

    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final String SLOT = "head";

    private CuriosTests() {
    }

    public static void register() {
        TestRegistry.addWithPlayers("curios_glasses_work", 100, CuriosTests::glasses);
        TestRegistry.addWithPlayers("curios_glasses_only_once", 100, CuriosTests::onlyOnce);
        TestRegistry.addWithPlayers("curios_inventory_manager", 100, CuriosTests::inventoryManager);
    }

    private static IDynamicStackHandler slots(GameTestHelper helper, ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player)
            .flatMap(inventory -> inventory.getStacksHandler(SLOT))
            .orElseThrow(() -> helper.assertionException("players should have a curios head slot"))
            .getStacks();
    }

    private static void glasses(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper, POS);
        IDynamicStackHandler slots = slots(helper, player);
        ItemStack glasses = new ItemStack(APItems.SMART_GLASSES.get());
        helper.assertTrue(slots.isItemValid(0, glasses), "glasses should fit into the head slot");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        slots.setStackInSlot(0, glasses);
        tick(helper, player, slots);
        SmartGlassesComputer[] computer = new SmartGlassesComputer[1];

        helper.startSequence()
            .thenWaitUntil(() -> {
                computer[0] = SmartGlassesItem.getServerComputer(helper.getLevel().getServer(), slots.getStackInSlot(0));
                helper.assertTrue(computer[0] != null && computer[0].isEquipped(), "glasses in the curios slot should run their computer");
            })
            .thenExecute(() -> {
                SmartGlassesItemHandler handler = new SmartGlassesItemHandler(slots.getStackInSlot(0), computer[0]);
                handler.insertItem(0, new ItemStack(APBlocks.GEO_SCANNER.get()), false);
                handler.insertItem(SmartGlassesSlot.MODULE_SLOT_OFFSET, new ItemStack(APItems.NIGHT_VISION_MODULE.get()), false);
                handler.insertItem(SmartGlassesSlot.MODULE_SLOT_OFFSET + 1, new ItemStack(APItems.OVERLAY_MODULE.get()), false);
                computer[0].turnOn();
            })
            .thenWaitUntil(() -> {
                helper.assertValueEqual(computer[0].getPeripheral(ComputerSide.TOP).getType(), "geo_scanner", "peripheral on the top side");
                helper.assertTrue(computer[0].getModule(NightVisionModule.class) != null, "the module should be loaded");
                helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "the modules should tick");
            })
            .thenExecute(() -> slots.setStackInSlot(0, ItemStack.EMPTY))
            .thenWaitUntil(() -> {
                helper.assertFalse(computer[0].isEquipped(), "isEquipped() after taking the glasses off");
                helper.assertFalse(TestPlayers.payloads(player, RenderableObjectClearPacket.class).isEmpty(), "taking the glasses off should clear the overlay");
            })
            .thenSucceed();
    }

    // Curios does not tick its slots on the game test server, because that is neither a dedicated server nor has a client
    private static void tick(GameTestHelper helper, ServerPlayer player, IDynamicStackHandler slots) {
        SlotContext context = new SlotContext(SLOT, player, 0, false, true);
        ItemStack[] previous = {ItemStack.EMPTY};
        helper.onEachTick(() -> {
            ItemStack stack = slots.getStackInSlot(0);
            if (stack.isEmpty() && !previous[0].isEmpty())
                CuriosApi.getCurio(previous[0]).orElseThrow().onUnequip(context, stack);
            if (!stack.isEmpty()) {
                stack.inventoryTick(helper.getLevel(), player, null);
                CuriosApi.getCurio(stack).orElseThrow().curioTick(context);
            }
            previous[0] = stack;
        });
    }

    private static void onlyOnce(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.create(helper, POS);
        IDynamicStackHandler slots = slots(helper, player);
        ItemStack held = new ItemStack(APItems.SMART_GLASSES_NETHERITE.get());
        slots.setStackInSlot(0, new ItemStack(APItems.SMART_GLASSES.get()));
        helper.assertFalse(held.canEquip(EquipmentSlot.HEAD, player), "a second pair should not fit into the helmet slot");
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        held.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty(), "using a second pair should not equip it");

        slots.setStackInSlot(0, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(APItems.SMART_GLASSES.get()));
        helper.assertFalse(slots.isItemValid(0, held), "a second pair should not fit into the curios slot");

        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickItem(player, InteractionHand.MAIN_HAND));
        helper.assertTrue(slots.getStackInSlot(0).is(APItems.SMART_GLASSES_NETHERITE.get()), "right click should use the curios slot when a helmet is worn");
        helper.succeed();
    }

    private static void inventoryManager(GameTestHelper helper) throws LuaException {
        ServerPlayer player = TestPlayers.create(helper, POS);
        IDynamicStackHandler slots = slots(helper, player);
        helper.setBlock(POS, APBlocks.INVENTORY_MANAGER.get());
        helper.setBlock(POS.east(), Blocks.CHEST);
        InventoryManagerEntity manager = helper.getBlockEntity(POS, InventoryManagerEntity.class);
        ItemStack card = new ItemStack(APItems.MEMORY_CARD.get());
        card.set(APDataComponents.OWNER.get(), player.getUUID());
        manager.setItem(0, card);
        ChestBlockEntity chest = helper.getBlockEntity(POS.east(), ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.STONE));
        chest.setItem(1, new ItemStack(APItems.SMART_GLASSES.get()));

        TestComputer computer = new TestComputer();
        manager.getPeripheral().attach(computer);
        InventoryManagerCuriosPlugin curios = new InventoryManagerCuriosPlugin(manager.getPeripheral());
        helper.assertValueEqual(curios.getCuriosSizes().get(SLOT), 1, "head slots getCuriosSizes() returns");
        helper.assertValueEqual(LuaResults.number(helper, "importCuriosItem", curios.importCuriosItem(computer, SLOT, "@east", Optional.empty())), 1L, "imported items");
        helper.assertTrue(slots.getStackInSlot(0).is(APItems.SMART_GLASSES.get()), "only the glasses fit into the slot");
        Map<?, ?> item = (Map<?, ?>) ((Map<?, ?>) curios.listCurios().get(SLOT)).get(1);
        helper.assertValueEqual(item.get("name"), "advancedperipherals:smart_glasses", "name listCurios() returns");
        helper.assertValueEqual(item.get("isActive"), true, "isActive of the slot");

        PlayerStorageItemWrapper wrapper = curios.wrapCuriosStorageItem(computer, SLOT, 1);
        helper.assertTrue(wrapper != null && wrapper.isValid(), "wrapCuriosStorageItem() should wrap the glasses");
        chest.setItem(2, new ItemStack(APItems.OVERLAY_MODULE.get()));
        helper.assertValueEqual(LuaResults.number(helper, "importItem", wrapper.importItem("@east", Optional.of(Map.of("name", "advancedperipherals:overlay_module")))), 1L, "modules moved into the glasses");
        helper.assertTrue(SmartGlassesItemHandler.loadItems(slots.getStackInSlot(0)).get(SmartGlassesSlot.MODULE_SLOT_OFFSET).is(APItems.OVERLAY_MODULE.get()), "the worn glasses should have the module");
        helper.assertValueEqual(LuaResults.number(helper, "exportItem", wrapper.exportItem("@east", Optional.empty())), 1L, "modules moved out of the glasses");
        helper.assertTrue(curios.wrapCuriosStorageItem(computer, SLOT, 2) == null, "a slot that does not exist should not be wrapped");

        helper.assertValueEqual(LuaResults.number(helper, "exportCuriosItem", curios.exportCuriosItem(computer, SLOT, "@east", Optional.empty())), 1L, "exported items");
        helper.assertTrue(slots.getStackInSlot(0).isEmpty(), "the slot should be empty after the export");
        helper.succeed();
    }
}
