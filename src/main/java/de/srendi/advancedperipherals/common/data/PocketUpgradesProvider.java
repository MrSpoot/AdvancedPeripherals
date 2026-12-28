package de.srendi.advancedperipherals.common.data;

import net.minecraft.world.item.ItemStackTemplate;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketChatBoxUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketDistanceDetectorUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketEnvironmentUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketGeoScannerUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketInventoryManagerUpgrade;
import de.srendi.advancedperipherals.common.addons.computercraft.pocket.PocketPlayerDetectorUpgrade;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.setup.CCRegistration;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

public class PocketUpgradesProvider {

    public static void addUpgrades(BootstrapContext<IPocketUpgrade> upgrades) {
        upgrades.register(id(CCRegistration.ID.Pocket.CHATTY), new PocketChatBoxUpgrade(new ItemStackTemplate(APBlocks.CHAT_BOX.get().asItem())));
        upgrades.register(id(CCRegistration.ID.Pocket.DISTANCE), new PocketDistanceDetectorUpgrade(new ItemStackTemplate(APBlocks.DISTANCE_DETECTOR.get().asItem())));
        upgrades.register(id(CCRegistration.ID.Pocket.ENVIRONMENT), new PocketEnvironmentUpgrade(new ItemStackTemplate(APBlocks.ENVIRONMENT_DETECTOR.get().asItem())));
        upgrades.register(id(CCRegistration.ID.Pocket.GEOSCANNER), new PocketGeoScannerUpgrade(new ItemStackTemplate(APBlocks.GEO_SCANNER.get().asItem())));
        upgrades.register(id(CCRegistration.ID.Pocket.INVENTORY_MANAGER), new PocketInventoryManagerUpgrade(new ItemStackTemplate(APBlocks.INVENTORY_MANAGER.get().asItem())));
        upgrades.register(id(CCRegistration.ID.Pocket.PLAYER), new PocketPlayerDetectorUpgrade(new ItemStackTemplate(APBlocks.PLAYER_DETECTOR.get().asItem())));
    }

    public static ResourceKey<IPocketUpgrade> id(Identifier id) {
        return ResourceKey.create(IPocketUpgrade.REGISTRY, id);
    }
}
