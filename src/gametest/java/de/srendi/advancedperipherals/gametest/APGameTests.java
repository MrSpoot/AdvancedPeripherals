package de.srendi.advancedperipherals.gametest;

import de.srendi.advancedperipherals.gametest.glasses.CuriosTests;
import de.srendi.advancedperipherals.gametest.glasses.OverlayTests;
import de.srendi.advancedperipherals.gametest.glasses.SmartChestplateTests;
import de.srendi.advancedperipherals.gametest.glasses.SmartGlassesTests;
import de.srendi.advancedperipherals.gametest.ae2.MEBridgeTests;
import de.srendi.advancedperipherals.gametest.dimstorage.DimStorageTests;
import de.srendi.advancedperipherals.gametest.oritech.OritechLogisticsTests;
import de.srendi.advancedperipherals.gametest.oritech.OritechMachineTests;
import de.srendi.advancedperipherals.gametest.oritech.OritechReactorTests;
import de.srendi.advancedperipherals.gametest.peripheral.BlockPeripheralTests;
import de.srendi.advancedperipherals.gametest.peripheral.EnergyDetectorTests;
import de.srendi.advancedperipherals.gametest.peripheral.IntegrationTests;
import de.srendi.advancedperipherals.gametest.powah.PowahTests;
import de.srendi.advancedperipherals.gametest.rs.RSBridgeTests;
import de.srendi.advancedperipherals.gametest.turtle.PocketUpgradeTests;
import de.srendi.advancedperipherals.gametest.turtle.TurtleUpgradeTests;
import de.srendi.advancedperipherals.gametest.peripheral.PlayerPeripheralTests;
import de.srendi.advancedperipherals.gametest.peripheral.SmartRailTests;
import de.srendi.advancedperipherals.gametest.ae2.MEBridgeAdvancedAETests;
import de.srendi.advancedperipherals.gametest.ae2.MEBridgeExtendedAETests;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

/**
 * Entry point of the game test mod.
 * <p>
 * Every integration registers its tests only when the mods it needs are loaded. Running the test server with a
 * different set of mods therefore runs exactly the tests that apply, and the core tests always run, which also checks
 * that Advanced Peripherals works without any of the optional mods.
 */
@Mod(APGameTests.MOD_ID)
public final class APGameTests {

    public static final String MOD_ID = "aptest";

    public APGameTests(IEventBus modBus) {
        ModList mods = ModList.get();

        CoreTests.register();
        ChunkManagerTests.register();
        BlockPeripheralTests.register();
        PlayerPeripheralTests.register();
        SmartRailTests.register();
        TradeTests.register();
        SmartGlassesTests.register();
        SmartChestplateTests.register();
        OverlayTests.register();
        if (mods.isLoaded("curios"))
            CuriosTests.register();
        IntegrationTests.register();
        TurtleUpgradeTests.register();
        PocketUpgradeTests.register();
        if (mods.isLoaded("powah")) {
            EnergyDetectorTests.register();
            PowahTests.register();
        }
        if (mods.isLoaded("dimstorage"))
            DimStorageTests.register();
        if (mods.isLoaded("ae2")) {
            MEBridgeTests.register();
            if (mods.isLoaded("extendedae"))
                MEBridgeExtendedAETests.register();
            if (mods.isLoaded("advanced_ae"))
                MEBridgeAdvancedAETests.register();
        }

        if (mods.isLoaded("refinedstorage"))
            RSBridgeTests.register();
        if (mods.isLoaded("oritech")) {
            OritechReactorTests.register();
            OritechMachineTests.register();
            OritechLogisticsTests.register();
        }

        TestRegistry.register(modBus);
    }
}
