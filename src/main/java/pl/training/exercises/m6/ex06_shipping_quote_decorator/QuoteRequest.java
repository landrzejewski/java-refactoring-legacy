package pl.training.exercises.m6.ex06_shipping_quote_decorator;

import java.math.BigDecimal;

/** Zapytanie o wycenę przesyłki: wartość paczki i zaznaczone usługi dodatkowe. Nie zmieniaj. */
public record QuoteRequest(BigDecimal parcelValue, boolean insurance, boolean cashOnDelivery,
                           boolean saturdayDelivery) {
}
