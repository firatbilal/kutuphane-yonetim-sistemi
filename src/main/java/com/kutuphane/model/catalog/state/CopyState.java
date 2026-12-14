package com.kutuphane.model.catalog.state;

/** State of one physical book copy. Unsupported transitions fail by default. */
public abstract class CopyState {

    public abstract CopyStatus getStatus();

    public CopyState lend() {
        throw invalidTransition("ödünç verilemez");
    }

    public CopyState giveBack() {
        throw invalidTransition("iade alınamaz");
    }

    public CopyState reserve() {
        throw invalidTransition("rezerve edilemez");
    }

    public CopyState releaseReservation() {
        throw invalidTransition("rezervasyondan çıkarılamaz");
    }

    public CopyState markLost() {
        throw invalidTransition("kayıp işaretlenemez");
    }

    public CopyState markDamaged() {
        throw invalidTransition("hasarlı işaretlenemez");
    }

    public CopyState restore() {
        throw invalidTransition("kullanıma döndürülemez");
    }

    private IllegalStateTransitionException invalidTransition(String operation) {
        return new IllegalStateTransitionException(
                "Durumu '" + getStatus().getDisplayName() + "' olan kopya " + operation + ".");
    }
}
