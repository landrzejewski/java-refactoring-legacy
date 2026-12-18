package pl.training.workshop.m7.s08_design_by_contract;

/** Pozycja w przedsprzedaży: sztuki ponad stan trafiają na listę oczekujących. Nie zmieniaj. */
public interface PreorderStock extends Stock {
    /** Sztuki zarezerwowane ponad stan, czekające na dostawę. */
    int backordered();
}
