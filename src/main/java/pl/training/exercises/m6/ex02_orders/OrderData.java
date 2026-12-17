package pl.training.exercises.m6.ex02_orders;

import java.math.BigDecimal;

/**
 * Dane zamówienia - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param phone numer telefonu klienta; może być {@code null} albo pusty, wtedy nie wysyłamy SMS
 */
public record OrderData(String number, String email, String phone, BigDecimal amount) {
}
