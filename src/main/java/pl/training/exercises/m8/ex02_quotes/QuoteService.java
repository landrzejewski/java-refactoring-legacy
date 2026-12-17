package pl.training.exercises.m8.ex02_quotes;

import java.math.BigDecimal;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko tę metodę.
 * Cena ma zawsze dwa miejsca po przecinku; przesyłkę, której nie da się wycenić, odrzuca {@link IllegalArgumentException}.
 */
public interface QuoteService {

    BigDecimal quote(Shipment shipment);
}
