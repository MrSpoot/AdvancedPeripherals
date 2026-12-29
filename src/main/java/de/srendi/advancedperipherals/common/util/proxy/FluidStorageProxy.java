package de.srendi.advancedperipherals.common.util.proxy;

import de.srendi.advancedperipherals.common.blocks.blockentities.FluidDetectorEntity;
import java.util.function.ToIntBiFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class FluidStorageProxy extends AbstractStorageProxy implements ResourceHandler<FluidResource> {

    private final FluidDetectorEntity fluidDetectorEntity;
    private Identifier lastTransfered = null;
    private Identifier pendingId = null;
    private Identifier wasReady = null;
    private volatile Identifier ready = null;
    private boolean receiving = false;

    public FluidStorageProxy(FluidDetectorEntity fluidDetectorEntity, int maxTransferRate) {
        super(maxTransferRate);
        this.fluidDetectorEntity = fluidDetectorEntity;
    }

    @Override
    public int size() {
        ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
        return storage != null ? storage.size() : 1;
    }

    @Override
    public FluidResource getResource(int index) {
        ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
        return storage != null ? storage.getResource(index) : FluidResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int index) {
        ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
        return storage != null ? storage.getAmountAsLong(index) : 0;
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
        return storage != null ? storage.getCapacityAsLong(index, resource) : 0;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
        return storage != null && storage.isValid(index, resource);
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return this.insert(resource, amount, transaction, (storage, limit) -> storage.insert(index, resource, limit, transaction));
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext transaction) {
        return this.insert(resource, amount, transaction, (storage, limit) -> storage.insert(resource, limit, transaction));
    }

    private int insert(FluidResource resource, int amount, TransactionContext transaction, ToIntBiFunction<ResourceHandler<FluidResource>, Integer> inserter) {
        if (this.receiving) {
            return 0;
        }
        this.receiving = true;
        try {
            ResourceHandler<FluidResource> storage = fluidDetectorEntity.getOutputStorage();
            if (storage == null) {
                return 0;
            }
            int transferred = inserter.applyAsInt(storage, (int) Math.min(amount, this.getTransferRate()));
            Identifier id = BuiltInRegistries.FLUID.getKey(resource.getFluid());
            // TODO: what if filler may transfer multiple types of fluids?
            this.wasReady = id;
            if (transferred > 0) {
                this.queueTransfered(transferred, transaction);
                this.pendingId = id;
            }
            return transferred;
        } finally {
            this.receiving = false;
        }
    }

    @Override
    protected void onTransfered(long amount) {
        super.onTransfered(amount);
        if (amount > 0) {
            this.lastTransfered = this.pendingId;
        }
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

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return 0;
    }
}
