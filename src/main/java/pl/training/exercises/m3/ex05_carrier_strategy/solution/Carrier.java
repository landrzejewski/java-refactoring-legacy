package pl.training.exercises.m3.ex05_carrier_strategy.solution;

import java.math.BigDecimal;

/**
 * Przewoźnik: wszystko, czym przewoźnicy się różnią, w jednym typie. To refaktoryzacja W KIERUNKU Strategii:
 * zatrzymujemy się, gdy nowy przewoźnik dotyka jednego miejsca - bez fabryki, rejestru i konfiguracji.
 */
interface Carrier {
    BigDecimal maxWeightKg();

    BigDecimal price(BigDecimal weightKg);

    String trackingUrl(String waybill);
}
