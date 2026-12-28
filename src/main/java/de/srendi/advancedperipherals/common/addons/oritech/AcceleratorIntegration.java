package de.srendi.advancedperipherals.common.addons.oritech;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.block.entity.accelerator.AcceleratorParticleLogic.ActiveParticle;
import rearth.oritech.block.entity.accelerator.ParticleAcceleratorBlockEntity;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Lets a computer watch an Oritech particle accelerator: the speed and position of the particle in the ring, e.g. to
 * show it on a monitor while tuning the ring, or to log the speed particles reach.
 * <p>
 * The particle items and the results of collisions are in the accelerator's inventory, which CC: Tweaked exposes
 * already.
 */
public class AcceleratorIntegration implements APGenericPeripheral {

    // Oritech's getParticle returns the last particle when none is running, so these tell them apart
    private static final @Nullable Field PARTICLE = OritechReflection.field(ParticleAcceleratorBlockEntity.class, "particle");
    private static final @Nullable Field LAST_PARTICLE = OritechReflection.field(ParticleAcceleratorBlockEntity.class, "lastParticle");

    @Override
    public String getPeripheralType() {
        return "oritech_particle_accelerator";
    }

    /**
     * @return whether a particle is in the ring. The accelerator injects the next particle item when none is.
     */
    @LuaFunction(mainThread = true)
    public final boolean isRunning(ParticleAcceleratorBlockEntity accelerator) throws LuaException {
        return OritechReflection.get(PARTICLE, accelerator) != null;
    }

    /**
     * @return the particle in the ring, nil if none: its speed, item, position and the gate it moves to
     */
    @LuaFunction(mainThread = true)
    public final @Nullable Map<String, Object> getParticle(ParticleAcceleratorBlockEntity accelerator) throws LuaException {
        ActiveParticle particle = (ActiveParticle) OritechReflection.get(PARTICLE, accelerator);
        if (particle == null)
            return null;
        Map<String, Object> result = describe(particle);
        if (!accelerator.activeItemParticle.isEmpty())
            result.put("item", BuiltInRegistries.ITEM.getKey(accelerator.activeItemParticle.getItem()).toString());
        return result;
    }

    /**
     * @return the last particle that left the ring, because it was too fast for a bend or found no next gate, nil if
     * none did yet. Particles that collided are not counted, their result is in the accelerator's inventory.
     */
    @LuaFunction(mainThread = true)
    public final @Nullable Map<String, Object> getLastExitedParticle(ParticleAcceleratorBlockEntity accelerator) throws LuaException {
        ActiveParticle particle = (ActiveParticle) OritechReflection.get(LAST_PARTICLE, accelerator);
        return particle == null ? null : describe(particle);
    }

    private static Map<String, Object> describe(ActiveParticle particle) {
        Map<String, Object> result = new HashMap<>();
        result.put("speed", particle.velocity);
        result.put("x", particle.position.x);
        result.put("y", particle.position.y);
        result.put("z", particle.position.z);
        if (particle.nextGate != null)
            result.put("nextGate", DronePortIntegration.position(particle.nextGate));
        return result;
    }
}
