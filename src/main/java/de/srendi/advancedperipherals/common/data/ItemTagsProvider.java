package de.srendi.advancedperipherals.common.data;

import de.srendi.advancedperipherals.common.addons.APAddon;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.addons.ae2.AE2Registries;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.setup.APTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

import java.util.concurrent.CompletableFuture;

public class ItemTagsProvider extends net.neoforged.neoforge.common.data.ItemTagsProvider {
    public ItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, AdvancedPeripherals.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(APTags.Items.SMART_GLASSES).add(APItems.SMART_GLASSES.get(), APItems.SMART_GLASSES_NETHERITE.get());

        // Not the constants of Curios, the tags must also be generated without it
        this.tag(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(APAddon.CURIOS.getModId(), "head"))).addTag(APTags.Items.SMART_GLASSES);

        AE2Registries.registerTags(this::tag);
    }
}
