package de.srendi.advancedperipherals.common.setup;

import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import com.google.common.collect.ImmutableSet;
import dan200.computercraft.shared.ModRegistry;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import java.util.function.Supplier;

public class APVillagers {
    public static final Supplier<PoiType> COMPUTER_SCIENTIST_POI = APRegistration.POI_TYPES.register(
        "computer_scientist",
        () -> new PoiType(ImmutableSet.copyOf(ModRegistry.Blocks.COMPUTER_ADVANCED.get().getStateDefinition().getPossibleStates()), 1, 1)
    );
    public static final Supplier<VillagerProfession> COMPUTER_SCIENTIST = APRegistration.VILLAGER_PROFESSIONS.register(
        "computer_scientist",
        () -> new VillagerProfession(
            Component.translatable("entity.minecraft.villager.advancedperipherals.computer_scientist"),
            holder -> holder.is(AdvancedPeripherals.getRL("computer_scientist")),
            holder -> holder.is(AdvancedPeripherals.getRL("computer_scientist")),
            ImmutableSet.of(),
            ImmutableSet.of(ModRegistry.Blocks.COMPUTER_ADVANCED.get()),
            SoundEvents.VILLAGER_WORK_TOOLSMITH,
            Int2ObjectMap.ofEntries(
                Int2ObjectMap.entry(1, tradeSet("computer_scientist/level_1")),
                Int2ObjectMap.entry(2, tradeSet("computer_scientist/level_2")),
                Int2ObjectMap.entry(3, tradeSet("computer_scientist/level_3")),
                Int2ObjectMap.entry(4, tradeSet("computer_scientist/level_4")),
                Int2ObjectMap.entry(5, tradeSet("computer_scientist/level_5"))
            )
        )
    );

    private static ResourceKey<TradeSet> tradeSet(String path) {
        return ResourceKey.create(Registries.TRADE_SET, AdvancedPeripherals.getRL(path));
    }

    public static void register() {
    }
}
