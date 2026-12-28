package de.srendi.advancedperipherals.common.data;

import de.srendi.advancedperipherals.common.setup.APBlocks;
import net.minecraft.tags.BlockTags;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.blocks.base.IHarvestableBlock;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class BlockTagsProvider extends net.neoforged.neoforge.common.data.BlockTagsProvider {
    /*
     * Just for note, this provider is designed also for external usage
     */

    @NotNull
    private final DeferredRegister<Block> blockRegistry;

    public BlockTagsProvider(@NotNull PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider, DeferredRegister<Block> registry) {
        super(packOutput, lookupProvider, AdvancedPeripherals.MOD_ID);
        this.blockRegistry = registry;
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        blockRegistry.getEntries().stream().map(DeferredHolder::get).forEach(block -> {
            if (!(block instanceof IHarvestableBlock harvesterBlock))
                throw new IllegalArgumentException("For any block you should define harvester logic!");
            tag(harvesterBlock.getHarvestTag()).add(block);
            tag(harvesterBlock.getToolTag()).add(block);
        });
        tag(BlockTags.RAILS).add(APBlocks.SMART_RAIL.get());
    }

    @NotNull
    @Override
    public String getName() {
        return "Block tags";
    }
}
