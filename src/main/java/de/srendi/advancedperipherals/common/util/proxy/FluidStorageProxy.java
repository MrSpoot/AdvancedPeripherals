package de.srendi.advancedperipherals.common.util.proxy;

import de.srendi.advancedperipherals.common.blocks.blockentities.FluidDetectorEntity;
import de.srendi.advancedperipherals.common.util.inventory.FluidUtil;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class FluidStorageProxy extends AbstractStorageProxy implements ResourceHandler<FluidResource> {
    private final FluidDetectorEntity fluidDetectorEntity;
    private final TransferJournal journal = new TransferJournal();
    private Identifier lastTransfered = null;
    private Identifier wasReady = null;
    private volatile Identifier ready = null;
    private boolean receiving = false;

    public FluidStorageProxy(FluidDetectorEntity fluidDetectorEntity, int maxTransferRate) {
        super(maxTransferRate);
        this.fluidDetectorEntity = fluidDetectorEntity;
    }

    @Nullable
    private ResourceHandler<FluidResource> getOutputTank(int index) {
        ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
        return storage == null || index >= storage.size() ? null : storage;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        Objects.checkIndex(index, size());
        ResourceHandler<FluidResource> storage = getOutputTank(index);
        return storage == null ? FluidResource.EMPTY : storage.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        Objects.checkIndex(index, size());
        ResourceHandler<FluidResource> storage = getOutputTank(index);
        return storage == null ? 0 : storage.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        Objects.checkIndex(index, size());
        ResourceHandler<FluidResource> storage = getOutputTank(index);
        return storage == null ? 0 : storage.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        Objects.checkIndex(index, size());
        ResourceHandler<FluidResource> storage = getOutputTank(index);
        return storage != null && storage.isValid(index, resource);
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (this.receiving) {
            return 0;
        }
        this.receiving = true;
        try {
            ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
            if (storage == null) {
                return 0;
            }
            journal.updateSnapshots(transaction);
            Identifier id = FluidUtil.getRegistryKey(resource.getFluid());
            // TODO: what if filler may transfer multiple types of fluids?
            this.wasReady = id;
            int transferred = storage.insert(resource, (int) Math.min(amount, this.getRemainingRate()), transaction);
            if (transferred > 0) {
                this.lastTransfered = id;
                this.onTransfered(transferred);
            }
            return transferred;
        } finally {
            this.receiving = false;
        }
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return 0;
    }

    @Override
    public String getLastTransferedId() {
        return this.lastTransfered == null ? null : this.lastTransfered.toString();
    }

    @Override
    public String getReadyTransferId() {
        return this.ready == null ? null : this.ready.toString();
    }

    @Override
    protected void resetStatus() {
        super.resetStatus();
        this.ready = this.wasReady;
        this.wasReady = null;
    }

    private record Snapshot(long transfered, @Nullable Identifier lastTransfered, @Nullable Identifier wasReady) {}

    private class TransferJournal extends SnapshotJournal<Snapshot> {
        @Override
        protected Snapshot createSnapshot() {
            return new Snapshot(getTransfered(), lastTransfered, wasReady);
        }

        @Override
        protected void revertToSnapshot(Snapshot snapshot) {
            setTransfered(snapshot.transfered());
            lastTransfered = snapshot.lastTransfered();
            wasReady = snapshot.wasReady();
        }
    }
}
