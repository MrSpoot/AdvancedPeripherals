package de.srendi.advancedperipherals.gametest.glasses;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.core.computer.ComputerSide;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesComputer;
import de.srendi.advancedperipherals.common.network.toclient.RenderableObjectBulkAddPacket;
import de.srendi.advancedperipherals.common.network.toclient.RenderableObjectBulkSyncPacket;
import de.srendi.advancedperipherals.common.network.toclient.RenderableObjectClearPacket;
import de.srendi.advancedperipherals.common.network.toclient.RenderableObjectDeletePacket;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.smartglasses.modules.ModulePeripheral;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.OverlayModule;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.OverlayObject;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.BlockObject;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.TextureObject;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestPlayers;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;

/**
 * Tests for the overlay module up to the packets the client gets
 */
public final class OverlayTests {

    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private OverlayTests() {
    }

    public static void register() {
        TestRegistry.addWithPlayers("overlay_objects_reach_client", 100, OverlayTests::sync);
        TestRegistry.addWithPlayers("overlay_object_types", 100, OverlayTests::types);
        TestRegistry.addWithPlayers("overlay_block_states", 100, OverlayTests::blockStates);
    }

    private static Object overlay(Glasses glasses) {
        return ((ModulePeripheral) glasses.computer().getPeripheral(ComputerSide.BACK)).getModule(new TestComputer(), "advancedperipherals:overlay");
    }

    private static Object create(Object overlay, String method, Map<?, ?> fields) throws LuaException {
        return Glasses.call(overlay, method, fields).getResult()[0];
    }

    private static void sync(GameTestHelper helper) throws LuaException {
        Glasses glasses = Glasses.wear(helper, POS);
        glasses.computer().setScreenSize(new SmartGlassesComputer.ScreenSize(854, 480, 2));
        glasses.install(helper, new ItemStack(APItems.OVERLAY_MODULE.get()));
        ServerPlayer player = glasses.player();
        glasses.computer().turnOn();
        Object overlay = overlay(glasses);
        helper.assertValueEqual(List.of(Glasses.call(overlay, "getGuiSize").getResult()), List.of(854, 480, 2d), "getGuiSize() of a module installed after the glasses were put on");
        Object text = create(overlay, "createText", Map.of("content", "hello", "x", 5, "gui", true));

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertValueEqual(TestPlayers.payloads(player, RenderableObjectBulkAddPacket.class).size(), 1, "packets adding objects"))
            .thenExecute(() -> run(helper, () -> Glasses.call(text, "setX", 20)))
            .thenWaitUntil(() -> helper.assertValueEqual(TestPlayers.payloads(player, RenderableObjectBulkSyncPacket.class).size(), 1, "packets updating objects"))
            .thenExecute(() -> run(helper, () -> {
                helper.assertValueEqual(((Number) Glasses.call(text, "getX").getResult()[0]).intValue(), 20, "getX()");
                helper.assertValueEqual(Glasses.call(overlay, "getObjectsCount").getResult()[0], 1, "getObjectsCount()");
                helper.assertValueEqual(Glasses.call(overlay, "removeObject", ((OverlayObject) text).getId()).getResult()[0], true, "removeObject()");
            }))
            .thenWaitUntil(() -> helper.assertValueEqual(TestPlayers.payloads(player, RenderableObjectDeletePacket.class).size(), 1, "packets removing objects"))
            .thenExecute(() -> player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY))
            .thenWaitUntil(() -> helper.assertFalse(TestPlayers.payloads(player, RenderableObjectClearPacket.class).isEmpty(), "taking the glasses off should clear the overlay"))
            .thenSucceed();
    }

    /**
     * Every type of object can be created with fields and arrives on the client with the same values
     */
    private static void types(GameTestHelper helper) throws LuaException {
        Glasses glasses = Glasses.wear(helper, POS, APItems.OVERLAY_MODULE.get());
        Object overlay = overlay(glasses);
        create(overlay, "createBlock", Map.of("block", "minecraft:furnace", "states", Map.of("lit", true)));
        create(overlay, "createBox", Map.of("sizeX", 3));
        create(overlay, "createSphere", Map.of("radius", 2));
        create(overlay, "createTorus", Map.of("majorRadius", 2, "minorRadius", 1));
        create(overlay, "createTriangle", Map.of("x1", 1, "y2", 1));
        create(overlay, "createCircle", Map.of("radius", 4, "filled", false));
        create(overlay, "createItem", Map.of("item", "minecraft:diamond"));
        create(overlay, "createLine", Map.of("endX", 10));
        create(overlay, "createRectangle", Map.of("sizeX", 5, "sizeY", 6, "color", 0xff0000));
        create(overlay, "createText", Map.of("content", "hello"));
        create(overlay, "createObject", "advancedperipherals:box");
        create(overlay, "createTexture", Map.of("width", 1, "height", 1, "image", Map.of(1, Map.of(1, 0xff00ff00))));

        OverlayModule module = glasses.computer().getModule(OverlayModule.class);
        module.bulkUpdate();
        helper.assertValueEqual(module.getObjects().size(), 12, "created objects");
        for (OverlayObject object : module.getObjects().values()) {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            object.encode(buffer);
            // The client side of a texture needs the render system
            if (object instanceof TextureObject)
                continue;
            OverlayObject client = object.getType().createClient(glasses.player().getUUID());
            client.decode(buffer);
            client.stepFields();
            helper.assertValueEqual(buffer.readableBytes(), 0, "bytes left after reading " + object);
            RegistryFriendlyByteBuf copy = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            client.encode(copy);
            helper.assertTrue(copy.equals(buffer.readerIndex(0)), "the client should have the same values for " + object);
        }
        helper.succeed();
    }

    private static Object create(Object overlay, String method, String type) throws LuaException {
        return Glasses.call(overlay, method, type).getResult()[0];
    }

    private static void blockStates(GameTestHelper helper) throws LuaException {
        Glasses glasses = Glasses.wear(helper, POS, APItems.OVERLAY_MODULE.get());
        BlockObject block = (BlockObject) create(overlay(glasses), "createBlock", Map.of("block", "minecraft:furnace", "states", Map.of("lit", true, "facing", "west")));
        Object[] result = block.getBlock().getResult();
        helper.assertValueEqual(result[0], "minecraft:furnace", "block name");
        helper.assertValueEqual(result[1], Map.of("lit", true, "facing", "west"), "block states");
        try {
            block.setStates(Map.of("nope", 1));
            throw helper.assertionException("setStates() should refuse an unknown state");
        } catch (LuaException e) {
            helper.succeed();
        }
    }

    private static void run(GameTestHelper helper, LuaRun run) {
        try {
            run.run();
        } catch (LuaException e) {
            throw helper.assertionException("unexpected Lua error: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface LuaRun {
        void run() throws LuaException;
    }
}
