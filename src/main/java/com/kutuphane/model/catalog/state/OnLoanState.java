package com.kutuphane.model.catalog.state;

public final class OnLoanState extends CopyState {

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.ON_LOAN;
    }

    @Override
    public CopyState giveBack() {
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
