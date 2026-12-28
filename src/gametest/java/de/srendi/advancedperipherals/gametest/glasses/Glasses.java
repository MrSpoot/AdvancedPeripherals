package de.srendi.advancedperipherals.gametest.glasses;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.IDynamicLuaObject;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.ObjectArguments;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesAPI;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesComputer;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesItemHandler;
import de.srendi.advancedperipherals.gametest.TestLuaContext;
import de.srendi.advancedperipherals.gametest.TestPlayers;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.Supplier;

// A player who wears smart glasses, together with what a program on them can access
record Glasses(ServerPlayer player, SmartGlassesComputer computer) {

    static Glasses wear(GameTestHelper helper, BlockPos pos, ItemLike... items) {
        ServerPlayer player = TestPlayers.create(helper, pos);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(APItems.SMART_GLASSES.get()));
        tick(helper, player);
        SmartGlassesComputer computer = SmartGlassesItem.getServerComputer(helper.getLevel().getServer(), stack(player));
        helper.assertTrue(computer != null, "worn glasses should create their computer");
        Glasses glasses = new Glasses(player, computer);
        for (ItemLike item : items)
            glasses.install(helper, new ItemStack(item));
        return glasses;
    }

    static ItemStack stack(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD);
    }

    SmartGlassesItemHandler handler() {
        return new SmartGlassesItemHandler(stack(player), computer);
    }

    void install(GameTestHelper helper, ItemStack stack) {
        SmartGlassesItemHandler handler = handler();
        for (int slot = 0; slot < handler.getSlots() && !stack.isEmpty(); slot++)
            stack = handler.insertItem(slot, stack, false);
        helper.assertTrue(stack.isEmpty(), "the glasses should accept " + stack);
    }

    // The connection of test players is not part of the server's list, which is what ticks the inventory of real players
    static void tick(GameTestHelper helper, ServerPlayer player) {
        helper.onEachTick(() -> {
            if (!player.isRemoved())
                player.doTick();
        });
        player.doTick();
    }

    SmartGlassesAPI api() {
        return (SmartGlassesAPI) SmartGlassesAPI.create((IComputerSystem) Proxy.newProxyInstance(
            Glasses.class.getClassLoader(),
            new Class<?>[]{IComputerSystem.class},
            (proxy, method, args) -> method.getName().equals("getComponent") ? (Supplier<SmartGlassesComputer>) () -> computer : null
        ));
    }

    static MethodResult call(Object object, String method, Object... args) throws LuaException {
        IDynamicLuaObject luaObject = (IDynamicLuaObject) object;
        int index = List.of(luaObject.getMethodNames()).indexOf(method);
        if (index < 0)
            throw new LuaException("no method " + method + ", there are " + List.of(luaObject.getMethodNames()));
        return luaObject.callMethod(TestLuaContext.INSTANCE, index, new ObjectArguments(args));
    }
}
