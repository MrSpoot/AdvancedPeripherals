package de.srendi.advancedperipherals.common.util.inventory;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Exposes one of our in-memory {@link IItemHandlerModifiable}s through the transaction based transfer api.
 */
public class SnapshotItemResourceHandler extends SnapshotJournal<ItemStack[]> implements ResourceHandler<ItemResource> {
    private final IItemHandlerModifiable handler;

    public SnapshotItemResourceHandler(IItemHandlerModifiable handler) {
        this.handler = handler;
    }

    @Override
    protected ItemStack[] createSnapshot() {
        ItemStack[] stacks = new ItemStack[this.handler.getSlots()];
        for (int i = 0; i < stacks.length; i++) {
            stacks[i] = this.handler.getStackInSlot(i).copy();
        }
        return stacks;
    }

    @Override
    protected void revertToSnapshot(ItemStack[] snapshot) {
        for (int i = 0; i < snapshot.length; i++) {
            if (!ItemStack.matches(this.handler.getStackInSlot(i), snapshot[i])) {
                this.handler.setStackInSlot(i, snapshot[i]);
            }
        }
    }

    @Override
    public int size() {
        return this.handler.getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(this.handler.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.handler.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        int limit = this.handler.getSlotLimit(index);
        return resource.isEmpty() ? limit : Math.min(limit, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return this.handler.isItemValid(index, resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int inserting = Math.min(amount, resource.getMaxStackSize());
        if (inserting == 0) {
            return 0;
        }
        this.updateSnapshots(transaction);
        return inserting - this.handler.insertItem(index, resource.toStack(inserting), false).getCount();
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || !resource.matches(this.handler.getStackInSlot(index))) {
            return 0;
        }
        this.updateSnapshots(transaction);
        return this.handler.extractItem(index, amount, false).getCount();
    }
}
