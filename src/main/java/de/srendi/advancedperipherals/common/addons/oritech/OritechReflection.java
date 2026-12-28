package de.srendi.advancedperipherals.common.addons.oritech;

import dan200.computercraft.api.lua.LuaException;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;

/**
 * Reads state Oritech keeps but has no getter for. When a field is missing, e.g. after Oritech renamed it, only the
 * functions using it fail, with a Lua error, instead of the whole integration.
 */
final class OritechReflection {

    private OritechReflection() {
    }

    static @Nullable Field field(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException e) {
            AdvancedPeripherals.LOGGER.warn("Oritech has no field {} in {}, the functions using it won't work", name, owner.getSimpleName());
            return null;
        }
    }

    static @Nullable Object get(@Nullable Field field, Object instance) throws LuaException {
        if (field == null)
            throw new LuaException("This version of Oritech is not supported");
        try {
            return field.get(instance);
        } catch (IllegalAccessException e) {
            throw new LuaException("This version of Oritech is not supported");
        }
    }
}
