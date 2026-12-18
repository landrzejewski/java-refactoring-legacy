package pl.training.exercises.m4.ex07_loyalty_points.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Naliczanie punktów za opłacone zamówienie. Nie zmieniaj sygnatury metody - używają jej testy. */
public class OrderService {

    /** 1 punkt za każde pełne 10 zł. Zwraca saldo punktów. */
    public int orderPaid(LoyaltyAccount account, BigDecimal total) {
        account.points = account.points + total.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        return account.points;
    }
}
