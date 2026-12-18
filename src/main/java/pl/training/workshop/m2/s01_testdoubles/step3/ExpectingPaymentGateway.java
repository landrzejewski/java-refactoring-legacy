package pl.training.workshop.m2.s01_testdoubles.step3;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.Ports.PaymentGateway;
import pl.training.workshop.shared.Money;

/**
 * Mock: z góry zna oczekiwany protokół i sam go weryfikuje. Używamy go tylko tutaj, bo liczba obciążeń karty
 * jest częścią kontraktu, a nie szczegółem implementacji.
 *
 * <p>Oczekiwania (karta i kwota) dostaje w konstruktorze, sprawdza je przy każdym wywołaniu {@link #charge}
 * i liczy wywołania. Liczbę sprawdza dopiero {@link #verify()}, bo w trakcie operacji mock nie wie, czy
 * wywołanie było ostatnie. Błędy dopisuje do wspólnego {@code Checks}, więc trafiają do tego samego
 * wyniku zestawu co pozostałe asercje.
 */
final class ExpectingPaymentGateway implements PaymentGateway {
    private final String expectedCard;
    private final Money expectedAmount;
    private final Checks checks;
    private int calls;

    ExpectingPaymentGateway(String expectedCard, Money expectedAmount, Checks checks) {
        this.expectedCard = expectedCard;
        this.expectedAmount = expectedAmount;
        this.checks = checks;
    }

    @Override
    public String charge(String card, Money amount) {
        calls++; // drugie wywołanie to drugie obciążenie karty
        checks.equal("karta", expectedCard, card);
        checks.equal("kwota obciążenia", expectedAmount, amount);
        return "AUTH-7";
    }

    void verify() {
        checks.equal("dokładnie jedno obciążenie", 1, calls);
    }
}
