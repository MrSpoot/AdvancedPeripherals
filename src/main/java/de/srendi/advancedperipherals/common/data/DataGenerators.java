package de.srendi.advancedperipherals.common.data;

import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.setup.APRegistration;
import net.minecraft.core.RegistrySetBuilder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = AdvancedPeripherals.MOD_ID, value = Dist.CLIENT)
public class DataGenerators {

    private DataGenerators() {
    }

    @SubscribeEvent
    public static void genData(GatherDataEvent.Client event) {
        event.createProvider(BlockStatesAndModelsProvider::new);
        event.createProvider(EnUsLanguageProvider::new);

        event.createProvider(RecipesProvider.Runner::new);
        event.createProvider(BlockLootTablesProvider::new);
        event.createProvider((output, lookup) -> new BlockTagsProvider(output, lookup, APRegistration.BLOCKS));
        event.createProvider(ItemTagsProvider::new);
        event.createProvider(PoiTypeProvider::new);
        event.createDatapackRegistryObjects(new RegistrySetBuilder()
                .add(ITurtleUpgrade.REGISTRY, TurtleUpgradesProvider::addUpgrades)
                .add(IPocketUpgrade.REGISTRY, PocketUpgradesProvider::addUpgrades));
    }

}
