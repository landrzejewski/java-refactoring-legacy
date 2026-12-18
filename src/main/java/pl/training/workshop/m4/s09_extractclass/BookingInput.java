package pl.training.workshop.m4.s09_extractclass;

import java.math.BigDecimal;
import java.util.List;

/**
 * Stabilne wejście testu: dane rezerwacji i lista prób płatności, wspólne dla wszystkich wariantów.
 *
 * @param phone numer telefonu w dowolnym zapisie (spacje, myślniki, prefiks +48)
 * @param cards kolejne próby płatności (każda próba to jedna karta)
 */
public record BookingInput(String id, String name, String email, String phone, BigDecimal amount,
                           List<String> cards) {
}
