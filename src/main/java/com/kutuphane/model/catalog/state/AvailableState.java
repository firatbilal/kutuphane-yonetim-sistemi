package com.kutuphane.model.catalog.state;

public final class AvailableState extends CopyState {

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.AVAILABLE;
    }

    @Override
    public CopyState lend() {
        return new OnLoanState();
    }

    @Override
    public CopyState reserve() {
        return new ReservedState();
    }

    @Override
    public CopyState markLost() {
        return new LostState();
    }

    @Override
    public CopyState markDamaged() {
        return new DamagedState();
    }
}
