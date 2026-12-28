package de.srendi.advancedperipherals.common.data;

import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.addons.ae2.AE2Registries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

public class ItemTagsProvider extends net.neoforged.neoforge.common.data.ItemTagsProvider {
    public ItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, AdvancedPeripherals.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        AE2Registries.registerTags(this::tag);
    }
}
