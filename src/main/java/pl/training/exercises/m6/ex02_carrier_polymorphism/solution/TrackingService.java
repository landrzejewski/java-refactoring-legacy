package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

/** Linki do śledzenia przesyłek w mailach do klientów. */
public class TrackingService {
    public String trackingUrl(Carrier carrier, String parcelNumber) {
        return carrier.trackingUrl(parcelNumber);
    }
}
