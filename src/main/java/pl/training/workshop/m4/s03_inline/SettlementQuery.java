package pl.training.workshop.m4.s03_inline;

/** Kontrakt sceny: czy zamówienie jest rozliczone. Nie zmieniaj. */
public interface SettlementQuery {
    boolean isSettled(PlacedOrder order);
}
