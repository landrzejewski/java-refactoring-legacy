package pl.training.exercises.m6.ex14_shipping_zones_singleton.solution;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pomiar kosztu: ile razy tabela stref została wczytana. Osobna klasa, a nie pole statyczne tabeli - patrz
 * „Na co uważać” w README (kolejność inicjalizacji pól statycznych w enum). Nie zmieniaj.
 */
public final class LoadCounter {
    private static final AtomicInteger LOADS = new AtomicInteger();

    private LoadCounter() {
    }

    public static int loads() {
        return LOADS.get();
    }

    static void loaded() {
        LOADS.incrementAndGet();
    }
}
