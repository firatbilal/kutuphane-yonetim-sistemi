package com.kutuphane.model.catalog.state;

public final class ReservedState extends CopyState {

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.RESERVED;
    }

    @Override
    public CopyState lend() {
        return new OnLoanState();
    }

    @Override
    public CopyState releaseReservation() {
        return new AvailableState();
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
