package de.srendi.advancedperipherals.common.blocks.blockentities;

import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.InventoryManagerPeripheral;
import de.srendi.advancedperipherals.common.blocks.base.IInventoryMenuBlock;
import de.srendi.advancedperipherals.common.blocks.base.PeripheralBlockEntity;
import de.srendi.advancedperipherals.common.container.InventoryManagerContainer;
import de.srendi.advancedperipherals.common.items.MemoryCardItem;
import de.srendi.advancedperipherals.common.setup.APBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static de.srendi.advancedperipherals.common.setup.APDataComponents.OWNER;

public class InventoryManagerEntity extends PeripheralBlockEntity<InventoryManagerPeripheral> implements IInventoryMenuBlock {

    private UUID owner = null;

    public InventoryManagerEntity(BlockPos pos, BlockState state) {
        super(APBlockEntityTypes.INVENTORY_MANAGER.get(), pos, state);
    }

    @Override
    @NotNull
    protected InventoryManagerPeripheral buildPeripheral() {
        return new InventoryManagerPeripheral(this);
    }

    public UUID getOwnerUUID() {
        return this.owner;
    }

    @Override
    @NotNull
    public Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    protected InventoryManagerContainer createMenu(int id, @NotNull Inventory playerInventory) {
        return new InventoryManagerContainer(id, playerInventory, this.getBlockPos(), this.getLevel());
    }

    @Override
    public int getInvSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @NotNull ItemStack itemStackIn, @Nullable Direction direction) {
        return itemStackIn.getItem() instanceof MemoryCardItem;
    }

    @Override
    public void setItem(int index, @NotNull ItemStack stack) {
        if (this.getLevel() == null || this.getLevel().isClientSide()) {
            super.setItem(index, stack);
            return;
        }
        if (stack.getItem() instanceof MemoryCardItem && stack.has(OWNER)) {
            this.owner = stack.remove(OWNER);
        } else {
            this.owner = null;
        }
        super.setItem(index, stack);
        this.sendUpdate();
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        this.owner = input.read("ownerId", UUIDUtil.CODEC).orElse(null);
        super.loadAdditional(input);
    }

    @Override
    protected void saveShared(@NotNull ValueOutput output) {
        super.saveShared(output);
        if (this.owner != null) {
            output.store("ownerId", UUIDUtil.CODEC, this.owner);
        } else {
            // This magic field is required for loadAdditional to run by an update packet,
            // since loadAdditional won't execute when the update tag is empty.
            output.putBoolean("_noOwnerId", true);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public ServerPlayer getOwnerPlayer() {
        if (this.owner == null) {
            return null;
        }
        return ((ServerLevel) this.getLevel()).getServer().getPlayerList().getPlayer(this.owner);
    }
}
