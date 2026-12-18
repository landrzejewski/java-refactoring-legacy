package pl.training.exercises.m6.ex02_carrier_polymorphism;

import java.time.LocalTime;
import java.util.Map;

/**
 * Kontrakt ćwiczenia: reguły przewoźnika odczytanego z wiersza bazy (kolumny {@code carrier_id},
 * {@code type} i - tylko dla DPD - {@code account}). Nie zmieniaj.
 */
public interface CarrierCatalog {
    /** Największa dopuszczalna waga paczki w kilogramach. */
    int maxParcelWeight(Map<String, Object> row);

    /** Adres strony śledzenia przesyłki dla klienta. */
    String trackingUrl(Map<String, Object> row, String parcelNumber);

    /** Godzina, do której magazyn musi nadać paczkę, żeby kurier odebrał ją tego samego dnia. */
    LocalTime pickupCutoff(Map<String, Object> row);
}
