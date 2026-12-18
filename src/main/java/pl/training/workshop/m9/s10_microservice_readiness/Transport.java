package pl.training.workshop.m9.s10_microservice_readiness;

import java.time.Duration;

/**
 * Transport sieciowy do usługi lojalności. Wywołanie trwa (opóźnienie nie jest zerowe), może się nie udać
 * ({@link TransportException}) albo przekroczyć limit czasu ({@link TransportTimeout}) - także wtedy, gdy
 * usługa żądanie już przetworzyła, a zgubiła się tylko odpowiedź. W testach: symulacja z fałszywym zegarem.
 */
public interface Transport {
    /** Brak limitu czasu: wywołujący czeka tyle, ile trwa odpowiedź. */
    Duration NO_TIMEOUT = Duration.ofDays(36_500);

    String send(String request, Duration timeout);
}
