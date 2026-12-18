package pl.training.workshop.m7.s10_booleanparameter.step2;

/**
 * Druga flaga jako typ (krok 2): OWN albo RENTED zamiast ownGlasses = true/false.
 *
 * Wartość mówi sama za siebie w miejscu wywołania, a nowy wariant (np. okulary kupione
 * na miejscu) to nowa stała, a nie kolejny parametr.
 */
public enum Glasses {
    OWN, RENTED
}
