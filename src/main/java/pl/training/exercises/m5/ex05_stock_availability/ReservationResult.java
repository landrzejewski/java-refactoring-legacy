package pl.training.exercises.m5.ex05_stock_availability;

import java.util.List;

/** Kontrakt ćwiczenia: wynik rezerwacji - wszystko albo nic; przy odmowie lista brakujących SKU w kolejności pozycji. */
public record ReservationResult(boolean reserved, List<String> missingSkus) {
}
