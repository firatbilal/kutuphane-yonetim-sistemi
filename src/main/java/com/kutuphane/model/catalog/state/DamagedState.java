package com.kutuphane.model.catalog.state;

public final class DamagedState extends CopyState {

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.DAMAGED;
    }

    @Override
    public CopyState restore() {
        return new AvailableState();
    }
}
