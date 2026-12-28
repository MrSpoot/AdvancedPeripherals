package de.srendi.advancedperipherals.gametest;

import net.neoforged.bus.api.IEventBus;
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
        CoreTests.register();
        TestRegistry.register(modBus);
    }
}
