package de.srendi.advancedperipherals.common.blocks.blockentities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.NBTStoragePeripheral;
import de.srendi.advancedperipherals.common.blocks.base.PeripheralBlockEntity;
import de.srendi.advancedperipherals.common.setup.APBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class NBTStorageEntity extends PeripheralBlockEntity<NBTStoragePeripheral> {

    private CompoundTag stored;

    public NBTStorageEntity(BlockPos pos, BlockState state) {
        super(APBlockEntityTypes.NBT_STORAGE.get(), pos, state);
        stored = new CompoundTag();
    }

    @Override
    @NotNull
    protected NBTStoragePeripheral buildPeripheral() {
        return new NBTStoragePeripheral(this);
    }

    public CompoundTag getStored() {
        return stored;
    }

    public void setStored(CompoundTag newStored) {
        stored = newStored;
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        output.store("storedData", CompoundTag.CODEC, stored);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        stored = input.read("storedData", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        super.loadAdditional(input);
    }

}
