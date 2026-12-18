package pl.training.workshop.m2.s01_observable_behavior.step3;

import java.math.BigDecimal;

import pl.training.workshop.m2.s01_observable_behavior.Mailer;

/**
 * Potwierdzenie płatności wyodrębnione z {@code PaymentService} (Extract Class).
 *
 * <p>Dostaje gotowy adres: klienta sprawdza {@code PaymentService} PRZED obciążeniem karty. Gdyby ta klasa
 * sama szukała adresu w bazie, wyjątek dla nieznanego klienta pojawiłby się dopiero po obciążeniu -
 * ten sam typ i komunikat, ale inny moment, czyli inne zachowanie (slajd 2.1).
 */
class ReceiptMailer {
    private final Mailer mailer;

    ReceiptMailer(Mailer mailer) {
        this.mailer = mailer;
    }

    void send(String email, String orderId, BigDecimal gross) {
        // %.2f bez Locale: separator dziesiętny nadal zależy od ustawień regionalnych serwera - jak w start
        mailer.send(email, "Platnosc " + orderId,
                "Otrzymalismy " + String.format("%.2f", gross) + " zl za zamowienie " + orderId);
    }
}
