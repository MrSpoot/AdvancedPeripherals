package de.srendi.advancedperipherals.common.util.proxy;

import de.srendi.advancedperipherals.common.blocks.blockentities.EnergyDetectorEntity;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class EnergyStorageProxy extends AbstractStorageProxy implements EnergyHandler {
    private static final String ENERGY_ID = "forge:energy";

    private final EnergyDetectorEntity energyDetectorTE;
    private final TransferJournal journal = new TransferJournal();
    private boolean lastTransfered = false;
    private boolean wasReady = false;
    private volatile boolean ready = false;
    private boolean receiving = false;

    public EnergyStorageProxy(EnergyDetectorEntity energyDetectorTE, int maxTransferRate) {
        super(maxTransferRate);
        this.energyDetectorTE = energyDetectorTE;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (this.receiving) {
            return 0;
        }
        this.receiving = true;
        try {
            EnergyHandler storage = energyDetectorTE.getOutputStorage();
            if (storage == null) {
                return 0;
            }
            journal.updateSnapshots(transaction);
            this.wasReady = true;
            int transferred = storage.insert((int) Math.min(amount, this.getRemainingRate()), transaction);
            if (transferred > 0) {
                this.lastTransfered = true;
                this.onTransfered(transferred);
            }
            return transferred;
        } finally {
            this.receiving = false;
        }
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return 0;
    }

    @Override
    public long getAmountAsLong() {
        EnergyHandler storage = energyDetectorTE.getOutputStorage();
        return storage == null ? 0 : storage.getAmountAsLong();
    }

    @Override
    public long getCapacityAsLong() {
        EnergyHandler storage = energyDetectorTE.getOutputStorage();
        return storage == null ? 0 : storage.getCapacityAsLong();
    }

    @Override
    public String getLastTransferedId() {
        return this.lastTransfered ? ENERGY_ID : null;
    }

    @Override
    public String getReadyTransferId() {
        return this.ready ? ENERGY_ID : null;
    }

    @Override
    protected void resetStatus() {
        super.resetStatus();
        this.ready = this.wasReady;
        this.wasReady = false;
    }

    private record Snapshot(long transfered, boolean lastTransfered, boolean wasReady) {}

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
