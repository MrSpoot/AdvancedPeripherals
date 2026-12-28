package de.srendi.advancedperipherals.common.village;

import com.mojang.serialization.MapCodec;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public enum TradesEnabledCondition implements LootItemCondition, StringRepresentable {
    COMPUTER_SCIENTIST("computer_scientist") {
        @Override
        public boolean test(LootContext context) {
            return APConfig.WORLD_CONFIG.enableComputerScientistTrades.get();
        }
    },
    WANDERING_TRADER("wandering_trader") {
        @Override
        public boolean test(LootContext context) {
            return APConfig.WORLD_CONFIG.enableWanderingTraderTrades.get();
        }
    };

    public static final MapCodec<TradesEnabledCondition> CODEC = StringRepresentable.fromEnum(TradesEnabledCondition::values).fieldOf("merchant");

    private final String name;

    TradesEnabledCondition(String name) {
        this.name = name;
    }

    @Override
    public MapCodec<TradesEnabledCondition> codec() {
        return CODEC;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
