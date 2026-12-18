package pl.training.exercises.m4.ex02_parcel_cost;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Koszt wysyłki i dzień odbioru paczki przez kuriera. Kontrakt - nie zmieniaj. */
public record ParcelQuote(BigDecimal cost, LocalDate pickupDate) {
}
