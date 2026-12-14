package com.kutuphane.model.catalog.state;

import java.util.function.Supplier;

/** Database-compatible status values and their corresponding copy states. */
public enum CopyStatus {
    AVAILABLE(AvailableState::new, "Rafta"),
    ON_LOAN(OnLoanState::new, "Ödünçte"),
    RESERVED(ReservedState::new, "Rezerve"),
    LOST(LostState::new, "Kayıp"),
    DAMAGED(DamagedState::new, "Hasarlı");

    private final Supplier<CopyState> stateFactory;
    private final String displayName;

    CopyStatus(Supplier<CopyState> stateFactory, String displayName) {
        this.stateFactory = stateFactory;
        this.displayName = displayName;
    }

    /** Kullanıcıya gösterilecek Türkçe ad. */
    public String getDisplayName() {
        return displayName;
    }

    public CopyState toState() {
        return stateFactory.get();
    }

    public static CopyStatus fromDatabase(String value) {
        return valueOf(value);
    }
}
