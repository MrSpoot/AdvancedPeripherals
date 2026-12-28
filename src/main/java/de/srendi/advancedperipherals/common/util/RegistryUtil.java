package de.srendi.advancedperipherals.common.util;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class RegistryUtil {
    @Nullable
    public static <T> T getRegistryEntry(String name, Registry<T> forgeRegistry) {
        Identifier location = Identifier.tryParse(name);

        if (location == null || !forgeRegistry.containsKey(location)) {
            return null;
        }
        return forgeRegistry.getValue(location);
    }

}
