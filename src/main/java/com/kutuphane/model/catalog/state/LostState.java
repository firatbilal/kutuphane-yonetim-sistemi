package com.kutuphane.model.catalog.state;

public final class LostState extends CopyState {

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.LOST;
    }

    @Override
    public CopyState restore() {
        return new AvailableState();
    }
}
