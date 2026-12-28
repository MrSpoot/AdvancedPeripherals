package de.srendi.advancedperipherals.common.setup;

import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import de.srendi.advancedperipherals.common.container.InventoryManagerContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;

public class APContainerTypes {
    public static final DeferredHolder<MenuType<?>, MenuType<InventoryManagerContainer>> INVENTORY_MANAGER_CONTAINER = APRegistration.CONTAINER_TYPES.register(
        "memory_card_container",
        () -> IMenuTypeExtension.create((windowId, inv, buf) -> {
            BlockPos pos = buf.readBlockPos();
            Level level = inv.player.level();
            return new InventoryManagerContainer(windowId, inv, pos, level);
        })
    );

    public static void register() {
    }
}
