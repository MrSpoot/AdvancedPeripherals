package de.srendi.advancedperipherals.common.smartglasses.modules.nightvision;

import de.srendi.advancedperipherals.common.items.base.BaseItem;
import de.srendi.advancedperipherals.common.smartglasses.SmartGlassesSideAccess;
import de.srendi.advancedperipherals.common.smartglasses.modules.IModuleItem;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class NightVisionModuleItem extends BaseItem implements IModuleItem<NightVisionModule> {
    public NightVisionModuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public Identifier moduleId() {
        return NightVisionModule.ID;
    }

    @Override
    @NotNull
    public NightVisionModule createModule(SmartGlassesSideAccess access) {
        return new NightVisionModule();
    }
}
