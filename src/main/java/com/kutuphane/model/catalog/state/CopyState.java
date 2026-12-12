package com.kutuphane.model.catalog.state;

/** State of one physical book copy. Unsupported transitions fail by default. */
public abstract class CopyState {

    public abstract CopyStatus getStatus();

    public CopyState lend() {
        throw invalidTransition("lend");
    }

    public CopyState giveBack() {
        throw invalidTransition("giveBack");
    }

    public CopyState reserve() {
        throw invalidTransition("reserve");
    }

    public CopyState releaseReservation() {
        throw invalidTransition("releaseReservation");
    }

    public CopyState markLost() {
        throw invalidTransition("markLost");
    }

    public CopyState markDamaged() {
        throw invalidTransition("markDamaged");
    }

    public CopyState restore() {
        throw invalidTransition("restore");
    }

    private IllegalStateTransitionException invalidTransition(String operation) {
        return new IllegalStateTransitionException(
                "Cannot " + operation + " a copy in " + getStatus() + " state");
    }
}
