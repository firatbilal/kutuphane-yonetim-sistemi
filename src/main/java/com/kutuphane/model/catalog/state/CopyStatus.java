package com.kutuphane.model.catalog.state;

import java.util.function.Supplier;

/** Database-compatible status values and their corresponding copy states. */
public enum CopyStatus {
    AVAILABLE(AvailableState::new),
    ON_LOAN(OnLoanState::new),
    RESERVED(ReservedState::new),
    LOST(LostState::new),
    DAMAGED(DamagedState::new);

    private final Supplier<CopyState> stateFactory;

    CopyStatus(Supplier<CopyState> stateFactory) {
        this.stateFactory = stateFactory;
    }

    public CopyState toState() {
        return stateFactory.get();
    }

    public static CopyStatus fromDatabase(String value) {
        return valueOf(value);
    }
}
