package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

import java.time.LocalTime;

/**
 * Przewoźnik jako zamknięta hierarchia rodzajów. Każda reguła jest abstrakcyjna, więc nowy przewoźnik
 * bez którejś z nich się nie skompiluje.
 */
public sealed interface Carrier permits Dpd, InPost, PocztaPolska {
    String id();

    int maxParcelWeight();

    String trackingUrl(String parcelNumber);

    LocalTime pickupCutoff();
}
