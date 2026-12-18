package pl.training.workshop.m3.s05_away_from_pattern.start;

import pl.training.workshop.m3.s05_away_from_pattern.PaymentGateway;

/** Fabryka z jednym wywołaniem konstruktora. Nie podejmuje żadnej decyzji (slajd 3.5 „Sygnały nadmiaru wzorca”). */
final class PaymentStrategyFactory {

    private PaymentStrategyFactory() {
    }

    static PaymentStrategy create(PaymentGateway gateway) {
        return new CardPaymentStrategy(gateway);
    }
}
