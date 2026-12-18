package pl.training.workshop.m3.s05_away_from_pattern.step1;

import java.math.BigDecimal;

/**
 * Dekorator „logujący”. Logowanie przeniesiono do bramki w 2023 roku; dekorator został i przekazuje wywołanie
 * bez żadnej zmiany. Zanim go usuniesz, sprawdź to: przeczytaj kod i uruchom testy.
 */
final class LoggingPaymentDecorator implements PaymentStrategy {
    private final PaymentStrategy inner;

    LoggingPaymentDecorator(PaymentStrategy inner) {
        this.inner = inner;
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        return inner.pay(orderId, amount);
    }
}
