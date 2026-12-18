package pl.training.exercises.m4.ex07_loyalty_points.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Odebranie punktów za zwrócony towar. Nie zmieniaj sygnatury metody - używają jej testy. */
public class ReturnService {

    /** Odbiera punkty naliczone za zwróconą kwotę. Zwraca saldo punktów (może być ujemne). */
    public int itemReturned(LoyaltyAccount account, BigDecimal refund) {
        account.points -= refund.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        return account.points;
    }
}
