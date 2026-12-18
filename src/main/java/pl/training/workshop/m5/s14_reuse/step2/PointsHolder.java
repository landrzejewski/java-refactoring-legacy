package pl.training.workshop.m5.s14_reuse.step2;

/**
 * Krok 2 sceny s14: Extract Interface, rola dla raportu.
 *
 * Wspólny kontrakt (właściciel i saldo punktów) jest prawdziwy dla obu kont, więc tu podtypowanie jest
 * uczciwe. Wymiany punktów na bilet w roli nie ma, bo konto firmowe jej nie wykonuje.
 */
public interface PointsHolder {
    String owner();

    int points();
}
