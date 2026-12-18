package pl.training.workshop.m9.s10_microservice_readiness.step3.loyaltyclient;

import java.math.BigDecimal;
import java.time.Duration;

import pl.training.workshop.m9.s10_microservice_readiness.AwardResult;
import pl.training.workshop.m9.s10_microservice_readiness.LoyaltyPort;
import pl.training.workshop.m9.s10_microservice_readiness.LoyaltyProtocol;
import pl.training.workshop.m9.s10_microservice_readiness.Transport;
import pl.training.workshop.m9.s10_microservice_readiness.TransportException;

/**
 * Krok 2: zdalny klient z limitem czasu, ograniczoną liczbą ponowień i kluczem idempotentności.
 *
 * <ul>
 *   <li>Limit czasu: płatność nie czeka dłużej niż {@link #TIMEOUT} na jedną próbę.</li>
 *   <li>Ponowienie: najwyżej {@link #MAX_ATTEMPTS} próby. Timeout nie znaczy „nie przetworzono” - odpowiedź
 *       mogła się zgubić - więc każda próba niesie ten sam klucz, a usługa przetwarza go tylko raz.</li>
 *   <li>Wynik zastępczy: po wyczerpaniu prób płatność przechodzi z punktami „w toku” (spójność ostateczna).</li>
 * </ul>
 */
public class RemoteLoyaltyClient implements LoyaltyPort {
    static final Duration TIMEOUT = Duration.ofSeconds(2);
    static final int MAX_ATTEMPTS = 3;

    private final Transport transport;

    public RemoteLoyaltyClient(Transport transport) {
        this.transport = transport;
    }

    @Override
    public AwardResult award(String orderId, String customerId, BigDecimal total) {
        String request = LoyaltyProtocol.award(idempotencyKey(orderId), customerId, total);
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return AwardResult.awarded(LoyaltyProtocol.parsePoints(transport.send(request, TIMEOUT)));
            } catch (TransportException e) {
                // ponawiamy: żądanie z tym samym kluczem jest bezpieczne nawet wtedy, gdy usługa już je przetworzyła
            }
        }
        return AwardResult.pendingAward();
    }

    /** Zapytanie bez skutków: jedna próba z limitem czasu, błąd przekazujemy wywołującemu. */
    @Override
    public int quote(String customerId, BigDecimal total) {
        return LoyaltyProtocol.parsePoints(transport.send(LoyaltyProtocol.quote(customerId, total), TIMEOUT));
    }

    /** Klucz zależy od zamówienia, nie od próby - to on czyni ponowienie bezpiecznym. */
    private static String idempotencyKey(String orderId) {
        return "award-" + orderId;
    }
}
