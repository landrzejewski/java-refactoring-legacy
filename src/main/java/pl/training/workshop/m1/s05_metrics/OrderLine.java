package pl.training.workshop.m1.s05_metrics;

/** Pozycja zamówienia: czy objęta promocją i czy gratis. */
public record OrderLine(String sku, boolean promoted, boolean free) {

    public boolean isPromoted() {
        return promoted;
    }

    public boolean isFree() {
        return free;
    }
}
