package de.srendi.advancedperipherals.common.addons.oritech;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.lua.IArguments;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.block.entity.interaction.DronePortEntity;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lets a computer run an Oritech drone port: choose where its drones fly, e.g. to send the output of a base to
 * whichever port needs it, see why a port doesn't send and see what is on its way to it.
 * <p>
 * Without this, the target can only be set with a target designator and the status is only shown in the port's
 * screen. Inventory, tanks and energy are exposed by CC: Tweaked already.
 */
public class DronePortIntegration implements APGenericPeripheral {

    private static final String STATUS_PREFIX = "message.oritech.drone.";
    // Oritech has no getter for the target
    private static final @Nullable Field TARGET = OritechReflection.field(DronePortEntity.class, "targetPosition");
    private static final @Nullable Field LAST_SENT_AT = OritechReflection.field(DronePortEntity.class, "lastSentAt");

    @Override
    public String getPeripheralType() {
        return "oritech_drone_port";
    }

    /**
     * @return whether the drone port multiblock is built completely
     */
    @LuaFunction(mainThread = true)
    public final boolean isFormed(DronePortEntity port) {
        return port.isActive(port.getBlockState());
    }

    /**
     * @return the drone port the drones fly to, nil if none is set
     */
    @LuaFunction(mainThread = true)
    public final @Nullable Map<String, Object> getTarget(DronePortEntity port) throws LuaException {
        GlobalPos target = (GlobalPos) OritechReflection.get(TARGET, port);
        if (target == null)
            return null;
        Map<String, Object> result = position(target.pos());
        result.put("dimension", target.dimension().identifier().toString());
        return result;
    }

    /**
     * Sets the drone port the drones fly to, like a target designator does. The target must be a drone port (or one of
     * its blocks) in a loaded chunk and, in the same dimension, at least 50 blocks away.
     * <p>
     * setTarget(x, y, z [, dimension]), the dimension is the one of this port if not given.
     *
     * @return true, or false and the reason (target_invalid, invalid_distance)
     */
    @LuaFunction(mainThread = true)
    public final MethodResult setTarget(DronePortEntity port, IArguments arguments) throws LuaException {
        BlockPos pos = new BlockPos(arguments.getInt(0), arguments.getInt(1), arguments.getInt(2));
        Level level = port.getLevel();
        if (level == null)
            return MethodResult.of(false, "target_invalid");
        ResourceKey<Level> dimension = level.dimension();
        if (arguments.count() > 3) {
            Identifier id = Identifier.tryParse(arguments.getString(3));
            if (id == null)
                throw new LuaException("Invalid dimension " + arguments.getString(3));
            dimension = ResourceKey.create(Registries.DIMENSION, id);
        }
        if (port.setTargetFromDesignator(GlobalPos.of(dimension, pos)))
            return MethodResult.of(true);
        return MethodResult.of(false, status(port));
    }

    /**
     * @return the last message of the port, as its screen shows it, e.g. target_set, target_invalid,
     * invalid_distance. nil if there is none.
     */
    @LuaFunction(mainThread = true)
    public final @Nullable String getStatus(DronePortEntity port) {
        return status(port);
    }

    /**
     * @return whether a drone left in the last 15 seconds. The port waits that long between drones.
     */
    @LuaFunction(mainThread = true)
    public final boolean isSending(DronePortEntity port) throws LuaException {
        // A port that never sent has lastSentAt 0, which Oritech counts as sending in the first 15 seconds of a world
        return port.getLevel() != null && (Long) OritechReflection.get(LAST_SENT_AT, port) > 0 && port.isSendingDrone();
    }

    /**
     * @return the delivery a drone is bringing to this port, nil if none. arrivesIn is in ticks.
     */
    @LuaFunction(mainThread = true)
    public final @Nullable Map<String, Object> getIncoming(DronePortEntity port) {
        DronePortEntity.DroneTransferData incoming = port.getIncomingPacket();
        Level level = port.getLevel();
        if (incoming == null || level == null)
            return null;
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> items = new ArrayList<>();
        for (ItemStack stack : incoming.transferredStacks()) {
            if (!stack.isEmpty())
                items.add(Map.of("name", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), "count", stack.getCount()));
        }
        result.put("items", items);
        FluidStack fluid = incoming.movedFluid();
        if (!fluid.isEmpty())
            result.put("fluid", Map.of("name", BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString(), "amount", fluid.getAmount()));
        result.put("arrivesIn", Math.max(0, incoming.arrivesAt() - level.getGameTime()));
        return result;
    }

    /**
     * @return the energy one flight to the current target takes
     */
    @LuaFunction(mainThread = true)
    public final long getFlightEnergy(DronePortEntity port) {
        return (long) port.getDisplayedEnergyUsage();
    }

    /**
     * @return whether the port sends drones. Ports are on unless a computer or a redstone addon turned them off.
     */
    @LuaFunction(mainThread = true)
    public final boolean isEnabled(DronePortEntity port) {
        return !port.disabledViaRedstone;
    }

    /**
     * Turns sending drones on or off, like a redstone addon in "input control" mode does. A port that is off still
     * receives drones. The setting is saved with the port.
     */
    @LuaFunction(mainThread = true)
    public final void setEnabled(DronePortEntity port, boolean enabled) {
        port.onRedstoneEvent(!enabled);
        port.setChanged();
    }

    private static @Nullable String status(DronePortEntity port) {
        String message = port.getStatusMessage();
        if (message == null || message.isEmpty())
            return null;
        return message.startsWith(STATUS_PREFIX) ? message.substring(STATUS_PREFIX.length()) : message;
    }

    static Map<String, Object> position(BlockPos pos) {
        Map<String, Object> result = new HashMap<>();
        result.put("x", pos.getX());
        result.put("y", pos.getY());
        result.put("z", pos.getZ());
        return result;
    }
}
