package de.srendi.advancedperipherals.common.util.proxy;

import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public abstract class AbstractStorageProxy implements IStorageProxy {
    private final long maxTransferRate;
    private volatile long transferRate;
    private long transfered = 0;
    private long pendingTransfered = 0;
    private final SnapshotJournal<Long> transferJournal = new SnapshotJournal<>() {
        @Override
        protected Long createSnapshot() {
            return AbstractStorageProxy.this.pendingTransfered;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            AbstractStorageProxy.this.pendingTransfered = snapshot;
        }

        @Override
        protected void onRootCommit(Long originalState) {
            long amount = AbstractStorageProxy.this.pendingTransfered;
            AbstractStorageProxy.this.pendingTransfered = 0;
            AbstractStorageProxy.this.onTransfered(amount);
        }
    };

    protected AbstractStorageProxy(long maxTransferRate) {
        this.maxTransferRate = maxTransferRate;
        this.transferRate = maxTransferRate;
    }

    @Override
    public long getMaxTransferRate() {
        return this.maxTransferRate;
    }

    @Override
    public long getTransferRate() {
        return this.transferRate;
    }

    @Override
    public void setTransferRate(long rate) {
        this.transferRate = Math.min(Math.max(rate, 0), this.maxTransferRate);
    }

    protected void resetStatus() {
        this.transfered = 0;
    }

    @Override
    public long getAndResetTransfered() {
        long transfered = this.transfered;
        this.resetStatus();
        return transfered;
    }

    protected void onTransfered(long amount) {
        this.transfered += amount;
    }

    /**
     * Counts the amount as transfered once the transaction is committed
     */
    protected void queueTransfered(long amount, TransactionContext transaction) {
        this.transferJournal.updateSnapshots(transaction);
        this.pendingTransfered += amount;
    }
}
