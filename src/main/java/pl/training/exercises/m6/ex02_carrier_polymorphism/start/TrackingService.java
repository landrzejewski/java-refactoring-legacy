package pl.training.exercises.m6.ex02_carrier_polymorphism.start;

/** Linki do śledzenia przesyłek w mailach do klientów. */
public class TrackingService {
    public String trackingUrl(Carrier carrier, String parcelNumber) {
        switch (carrier.getType()) {
            case DPD:
                return "https://tracking.dpd.example/" + carrier.getAccount() + "/" + parcelNumber;
            case INPOST:
                return "https://inpost.example/sledzenie?number=" + parcelNumber;
            default:
                return "https://emonitoring.poczta.example/?numer=" + parcelNumber;
        }
    }
}
