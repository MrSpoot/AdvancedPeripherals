package de.srendi.advancedperipherals.gametest.peripheral;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Simulates the world being saved and loaded again for a single block entity.
 */
public final class Persistence {

    private Persistence() {
    }

    /**
     * @return a new block entity loaded from what the block entity at the given position saves, like after a restart
     */
    public static BlockEntity reload(GameTestHelper helper, BlockPos pos) {
        BlockEntity entity = helper.getBlockEntity(pos, BlockEntity.class);
        CompoundTag saved = entity.saveWithFullMetadata(helper.getLevel().registryAccess());
        BlockEntity loaded = BlockEntity.loadStatic(entity.getBlockPos(), entity.getBlockState(), saved, helper.getLevel().registryAccess());
        if (loaded == null)
            throw helper.assertionException("The block entity at " + pos + " could not be loaded from its saved data: " + saved);
        return loaded;
    }
}
