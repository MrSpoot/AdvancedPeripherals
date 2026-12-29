package de.srendi.advancedperipherals.common.village;

import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.setup.APVillagers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;


@EventBusSubscriber
public class VillagerTrades {
    @SubscribeEvent
    public static void onVillagerDrop(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Villager villager)) {
            return;
        }
        if (villager.getVillagerData().profession().value() == APVillagers.COMPUTER_SCIENTIST.get()) {
            if (villager.level().getRandom().nextDouble() < 0.01) {
                event.getDrops().add(new ItemEntity(villager.level(), villager.getX(), villager.getEyeY(), villager.getZ(), new ItemStack(APItems.SMART_GLASSES.get())));
            }
        }
    }
}
