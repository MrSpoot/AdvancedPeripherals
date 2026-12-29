package de.srendi.advancedperipherals.common.util.proxy;

import de.srendi.advancedperipherals.common.blocks.blockentities.EnergyDetectorEntity;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class EnergyStorageProxy extends AbstractStorageProxy implements EnergyHandler {

    private final EnergyDetectorEntity energyDetectorTE;
    private boolean lastTransfered = false;
    private boolean wasReady = false;
    private volatile boolean ready = false;
    private boolean receiving = false;

    public EnergyStorageProxy(EnergyDetectorEntity energyDetectorTE, int maxTransferRate) {
        super(maxTransferRate);
        this.energyDetectorTE = energyDetectorTE;
    }

    @Override
    public int insert(int maxReceive, TransactionContext transaction) {
        if (this.receiving) {
            return 0;
        }
        this.receiving = true;
        try {
            EnergyHandler storage = energyDetectorTE.getOutputStorage();
            if (storage == null) {
                return 0;
            }
            int transferred = storage.insert((int) Math.min(maxReceive, this.getTransferRate()), transaction);
            this.wasReady = true;
            if (transferred > 0) {
                this.queueTransfered(transferred, transaction);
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
            this.lastTransfered = true;
        }
    }

    @Override
    public String getLastTransferedId() {
        return this.lastTransfered ? "forge:energy" : null;
    }

    @Override
    public String getReadyTransferId() {
        return this.ready ? "forge:energy" : null;
    }

    @Override
    protected void resetStatus() {
        super.resetStatus();
        this.ready = this.wasReady;
        this.wasReady = false;
    }

    @Override
    public long getAmountAsLong() {
        EnergyHandler storage = energyDetectorTE.getOutputStorage();
        return storage != null ? storage.getAmountAsLong() : 0;
    }

    @Override
    public long getCapacityAsLong() {
        EnergyHandler storage = energyDetectorTE.getOutputStorage();
        return storage != null ? storage.getCapacityAsLong() : 0;
    }

    @Override
    public int extract(int maxExtract, TransactionContext transaction) {
        return 0;
    }
}
