package de.srendi.advancedperipherals.common.setup;

import com.google.common.collect.ImmutableSet;
import dan200.computercraft.shared.ModRegistry;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;

public class APVillagers {
    public static final Supplier<PoiType> COMPUTER_SCIENTIST_POI = APRegistration.POI_TYPES.register(
        "computer_scientist",
        () -> new PoiType(ImmutableSet.copyOf(ModRegistry.Blocks.COMPUTER_ADVANCED.get().getStateDefinition().getPossibleStates()), 1, 1)
    );
    public static final Supplier<VillagerProfession> COMPUTER_SCIENTIST = APRegistration.VILLAGER_PROFESSIONS.register(
        "computer_scientist",
        () -> new VillagerProfession(
            Component.translatable("entity." + AdvancedPeripherals.MOD_ID + ".villager.computer_scientist"),
            holder -> holder.is(AdvancedPeripherals.getRL("computer_scientist")),
            holder -> holder.is(AdvancedPeripherals.getRL("computer_scientist")),
            ImmutableSet.of(),
            ImmutableSet.of(ModRegistry.Blocks.COMPUTER_ADVANCED.get()),
            SoundEvents.VILLAGER_WORK_TOOLSMITH,
            Int2ObjectMap.ofEntries(
                IntStream.rangeClosed(1, 5)
                    .mapToObj(level -> Int2ObjectMap.entry(level, ResourceKey.create(Registries.TRADE_SET, AdvancedPeripherals.getRL("computer_scientist/level_" + level))))
                    .toArray(Int2ObjectMap.Entry[]::new)
            )
        )
    );

    public static void register() {
    }
}
