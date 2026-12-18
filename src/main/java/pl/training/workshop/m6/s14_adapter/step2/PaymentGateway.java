package pl.training.workshop.m6.s14_adapter.step2;

import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: cel (Target) - preferowany interfejs płatności kina.
 *
 * <p>Zapisany w pojęciach kina, a nie dostawcy: kwota jako {@code Money}, numer rezerwacji,
 * odmowa jako {@code PaymentResult.declined}, a nie wyjątek. Tylko adaptery znają grosze,
 * XML i {@code RestPayException}.
 *
 * <p>Interfejs nie obiecuje więcej, niż dają dostawcy: np. nie mówi nic o bezpiecznym
 * ponowieniu płatności, bo żadna z bramek tego nie gwarantuje.
 */
public interface PaymentGateway {
    PaymentResult pay(String reservationId, Money amount);
}
