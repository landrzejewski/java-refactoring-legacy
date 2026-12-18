package pl.training.workshop.m9.s10_microservice_readiness;

/** Odpowiedź nie przyszła w limicie czasu. Nie wiadomo, czy usługa przetworzyła żądanie. */
public class TransportTimeout extends TransportException {
    public TransportTimeout(String message) {
        super(message);
    }
}
