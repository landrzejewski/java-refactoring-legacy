package pl.training.workshop.m1.s05_metrics.metrics;

/**
 * Niestabilność modułu wg R. Martina (slajd 1.5, „Metryki sprzężenia i spójności”): I = Ce / (Ca + Ce).
 * Ca (afferent) - klasy spoza modułu zależne od niego; Ce (efferent) - klasy modułu zależne od świata.
 */
public final class Coupling {

    private Coupling() {
    }

    /**
     * Wynik od 0 (stabilny: wiele zależy od niego, on od niczego - zmiana ma szeroki zasięg) do 1 (niestabilny).
     * Moduł bez żadnych zależności nie ma określonej niestabilności - to nie jest 0.
     */
    public static double instability(int ca, int ce) {
        if (ca < 0 || ce < 0) {
            throw new IllegalArgumentException("liczby zależności nie mogą być ujemne");
        }
        if (ca + ce == 0) {
            throw new IllegalArgumentException("moduł bez zależności: niestabilność nieokreślona (0/0)");
        }
        return (double) ce / (ca + ce);
    }
}
