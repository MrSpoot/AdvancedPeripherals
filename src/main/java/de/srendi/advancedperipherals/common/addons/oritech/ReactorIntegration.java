package de.srendi.advancedperipherals.common.addons.oritech;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector2i;
import rearth.oritech.block.blocks.reactor.ReactorRodBlock;
import rearth.oritech.block.entity.reactor.NuclearReactorControllerBlockEntity;
import rearth.oritech.block.entity.reactor.NuclearReactorControllerBlockEntity.ComponentStatistics;
import rearth.oritech.block.entity.reactor.ReactorCoolantAbsorberPortEntity;
import rearth.oritech.block.entity.reactor.ReactorFuelPortEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lets a computer monitor an Oritech nuclear reactor through its controller, so it can for example cut the redstone
 * signal to the reactor's redstone ports before the reactor melts down, or keep the stored energy within a range.
 * <p>
 * Oritech stops a reactor from loading new fuel while one of its redstone ports is powered, so a computer already
 * turns a reactor off with its own redstone output. This integration only adds what a computer cannot see otherwise:
 * the heat of every component, the fuel left in every rod and the energy in the controller (which, unlike the energy
 * ports, has no energy capability CC: Tweaked could read).
 * <p>
 * The heat and pulse values are those of the last reactor tick, like the reactor screen shows them.
 */
public class ReactorIntegration implements APGenericPeripheral {

    @Override
    public String getPeripheralType() {
        return "oritech_reactor";
    }

    /**
     * @return whether the controller found a valid reactor around it. Oritech checks the structure when a player
     * uses the controller and when the world loads.
     */
    @LuaFunction(mainThread = true)
    public final boolean isFormed(NuclearReactorControllerBlockEntity reactor) {
        return reactor.active;
    }

    /**
     * @return the heat of the hottest component. The reactor starts to melt down when this is above
     * {@link #getMaxHeat} while rods are running.
     */
    @LuaFunction(mainThread = true)
    public final int getHeat(NuclearReactorControllerBlockEntity reactor) {
        if (!reactor.active)
            return 0;
        int hottest = 0;
        for (ComponentStatistics stats : reactor.componentStats.values())
            hottest = Math.max(hottest, stats.storedHeat());
        return hottest;
    }

    @LuaFunction(mainThread = true)
    public final int getMaxHeat(NuclearReactorControllerBlockEntity reactor) {
        return NuclearReactorControllerBlockEntity.MAX_HEAT;
    }

    /**
     * @return the heat above which the reactor plays its warning sound
     */
    @LuaFunction(mainThread = true)
    public final int getWarningThreshold(NuclearReactorControllerBlockEntity reactor) {
        return reactor.warningHeatThreshold;
    }

    /**
     * Sets the heat above which the reactor plays its warning sound, the same setting the reactor screen has.
     */
    @LuaFunction(mainThread = true)
    public final void setWarningThreshold(NuclearReactorControllerBlockEntity reactor, int threshold) throws LuaException {
        if (threshold < 0)
            throw new LuaException("The warning threshold can't be negative");
        reactor.warningHeatThreshold = threshold;
        reactor.setChanged();
    }

    /**
     * @return the number of rods that produced energy in the last tick
     */
    @LuaFunction(mainThread = true)
    public final int getActiveRods(NuclearReactorControllerBlockEntity reactor) {
        if (!reactor.active || getSafeModeCooldown(reactor) > 0)
            return 0;
        int active = 0;
        for (Map.Entry<Vector2i, ComponentStatistics> entry : reactor.componentStats.entrySet()) {
            if (entry.getValue().receivedPulses() > 0 && componentAt(reactor, entry.getKey()).getBlock() instanceof ReactorRodBlock)
                active++;
        }
        return active;
    }

    /**
     * When the safe mode of Oritech is enabled in its config, an overheating reactor is turned off for a while
     * instead of exploding.
     *
     * @return the ticks until the reactor produces energy again, 0 if it is not turned off by the safe mode
     */
    @LuaFunction(mainThread = true)
    public final long getSafeModeCooldown(NuclearReactorControllerBlockEntity reactor) {
        Level level = reactor.getLevel();
        return level == null ? 0 : Math.max(0, reactor.disabledUntil - level.getGameTime());
    }

    @LuaFunction(mainThread = true)
    public final long getEnergy(NuclearReactorControllerBlockEntity reactor) {
        return reactor.energyStorage.getAmountAsLong();
    }

    @LuaFunction(mainThread = true)
    public final long getEnergyCapacity(NuclearReactorControllerBlockEntity reactor) {
        return reactor.energyStorage.getCapacityAsLong();
    }

    /**
     * Lists the components inside the reactor. Every component is a column of the same block, x and z are its
     * position in the reactor, from 0 at the corner with the lowest coordinates. Rods and heat absorbers list the
     * fuel of the port on top of their column.
     */
    @LuaFunction(mainThread = true)
    public final List<Map<String, Object>> getComponents(NuclearReactorControllerBlockEntity reactor) {
        List<Map<String, Object>> components = new ArrayList<>();
        if (!reactor.active)
            return components;

        for (Map.Entry<Vector2i, ComponentStatistics> entry : reactor.componentStats.entrySet()) {
            Vector2i localPos = entry.getKey();
            ComponentStatistics stats = entry.getValue();
            Map<String, Object> component = new HashMap<>();
            component.put("x", localPos.x);
            component.put("z", localPos.y);
            component.put("block", BuiltInRegistries.BLOCK.getKey(componentAt(reactor, localPos).getBlock()).toString());
            component.put("heat", stats.storedHeat());
            component.put("heatChanged", stats.heatChanged());
            component.put("pulses", stats.receivedPulses());

            BlockEntity port = reactor.getLevel().getBlockEntity(portPos(reactor, localPos));
            if (port instanceof ReactorFuelPortEntity fuelPort) {
                component.put("fuel", fuelPort.availableFuel);
                component.put("fuelCapacity", fuelPort.currentFuelOriginalCapacity);
            } else if (port instanceof ReactorCoolantAbsorberPortEntity absorberPort) {
                component.put("fuel", absorberPort.availableFuel);
                component.put("fuelCapacity", absorberPort.currentFuelOriginalCapacity);
            }
            components.add(component);
        }
        return components;
    }

    // The components start one block inside the lowest corner of the reactor, the ports sit in the top wall
    private static BlockState componentAt(NuclearReactorControllerBlockEntity reactor, Vector2i localPos) {
        BlockPos pos = reactor.areaMin.offset(1 + localPos.x, 1, 1 + localPos.y);
        return reactor.getLevel().getBlockState(pos);
    }

    private static BlockPos portPos(NuclearReactorControllerBlockEntity reactor, Vector2i localPos) {
        return new BlockPos(reactor.areaMin.getX() + 1 + localPos.x, reactor.areaMax.getY(), reactor.areaMin.getZ() + 1 + localPos.y);
    }
}
