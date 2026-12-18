package pl.training.workshop.m2.s02_two_hats.step3;

import pl.training.workshop.m2.s02_two_hats.TrackingLinks;

/** Link śledzenia. Tworzona przez refleksję z nazwy w {@code carriers.properties} - nazwa klasy jest częścią konfiguracji. */
public class CourierTracking implements TrackingLinks {
    @Override
    public String url(String parcelNumber) {
        return "https://kurier.example/track?n=" + parcelNumber;
    }
}
