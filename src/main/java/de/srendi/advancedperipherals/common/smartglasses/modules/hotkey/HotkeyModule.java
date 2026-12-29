package de.srendi.advancedperipherals.common.smartglasses.modules.hotkey;

import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesSideAccess;
import de.srendi.advancedperipherals.common.smartglasses.modules.IModule;
import de.srendi.advancedperipherals.common.smartglasses.modules.IModuleFunctions;
import net.minecraft.resources.Identifier;

public class HotkeyModule implements IModule {
    public static final Identifier ID = AdvancedPeripherals.getRL("hotkey");

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public IModuleFunctions getFunctions(SmartGlassesSideAccess smartGlassesAccess) {
        return null;
    }

}
