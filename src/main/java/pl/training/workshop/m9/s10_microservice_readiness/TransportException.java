package pl.training.workshop.m9.s10_microservice_readiness;

/** Wywołanie sieciowe nie powiodło się (połączenie odrzucone, usługa niedostępna). */
public class TransportException extends RuntimeException {
    public TransportException(String message) {
        super(message);
    }
}
