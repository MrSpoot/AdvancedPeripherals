package de.srendi.advancedperipherals.gametest;

import de.srendi.advancedperipherals.common.addons.APAddon;
import net.neoforged.fml.ModList;

/**
 * Tests that run with every mod combination.
 */
public final class CoreTests {

    private CoreTests() {
    }

    public static void register() {
        // AP decides once at startup which integrations are active. If this is wrong, every integration either
        // crashes (mod missing but used) or silently does nothing (mod present but ignored).
        TestRegistry.add("addons_match_loaded_mods", 20, helper -> {
            ModList mods = ModList.get();
            for (APAddon addon : APAddon.values()) {
                helper.assertValueEqual(addon.isLoaded(), mods.isLoaded(addon.getModId()), "APAddon." + addon.name() + ".isLoaded()");
            }
            helper.succeed();
        });
    }
}
