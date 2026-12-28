package de.srendi.advancedperipherals.common.addons.curios;

import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.setup.APItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotResult;

import java.util.function.Predicate;

public final class CuriosRegistries {
    private CuriosRegistries() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
            CuriosCapability.ITEM,
            (stack, ignored) -> new SmartGlassesCurio((SmartGlassesItem) stack.getItem(), stack),
            APItems.SMART_GLASSES.get(), APItems.SMART_GLASSES_NETHERITE.get()
        );
    }

    /**
     * @return the first matching stack in an active, not cosmetic curios slot
     */
    public static ItemStack findEquipped(LivingEntity entity, Predicate<ItemStack> filter) {
        return CuriosApi.getCuriosInventory(entity)
            .flatMap(inventory -> inventory.findFirstCurio(filter))
            .map(SlotResult::stack)
            .orElse(ItemStack.EMPTY);
    }
}
