package pl.training.exercises.m7.ex08_gift_card_contract;

import java.math.BigDecimal;

/**
 * Kwota w walucie. Celowo bez walidacji: {@code new Money(new BigDecimal("-5"), "PLN")} da się utworzyć, więc
 * pilnowanie dodatniej kwoty należy do kontraktu {@code charge}. Nie zmieniaj.
 */
public record Money(BigDecimal amount, String currency) {
    public static Money pln(String amount) {
        return new Money(new BigDecimal(amount), "PLN");
    }
}
