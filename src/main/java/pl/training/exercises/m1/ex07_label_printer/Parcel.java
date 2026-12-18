package pl.training.exercises.m1.ex07_label_printer;

import java.math.BigDecimal;

/** Przesyłka do oklejenia etykietą przewoźnika. */
public record Parcel(String recipient, String street, String zip, String city, BigDecimal weightKg) {
}
