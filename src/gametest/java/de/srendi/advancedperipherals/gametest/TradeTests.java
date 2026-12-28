package de.srendi.advancedperipherals.gametest;

import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Tests for the trades of the computer scientist, which are data files with a condition for the config.
 */
public final class TradeTests {

    private TradeTests() {
    }

    public static void register() {
        TestRegistry.add("computer_scientist_trades", 20, TradeTests::computerScientist);
    }

    private static void computerScientist(GameTestHelper helper) {
        for (int level = VillagerData.MIN_VILLAGER_LEVEL; level <= VillagerData.MAX_VILLAGER_LEVEL; level++)
            helper.assertValueEqual(offers(helper, level).size(), 2, "number of offers a level " + level + " computer scientist gets");

        ModConfigSpec.BooleanValue enabled = APConfig.WORLD_CONFIG.enableComputerScientistTrades;
        enabled.set(false);
        try {
            helper.assertTrue(offers(helper, 1).isEmpty(), "there should be no offers with the trades disabled in the config");
        } finally {
            enabled.set(true);
        }
        helper.succeed();
    }

    private static MerchantOffers offers(GameTestHelper helper, int level) {
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(4, 1, 4));
        villager.setVillagerData(villager.getVillagerData()
            .withProfession(BuiltInRegistries.VILLAGER_PROFESSION.get(AdvancedPeripherals.getRL("computer_scientist")).orElseThrow())
            .withLevel(level));
        MerchantOffers offers = villager.getOffers();
        villager.discard();
        return offers;
    }
}
