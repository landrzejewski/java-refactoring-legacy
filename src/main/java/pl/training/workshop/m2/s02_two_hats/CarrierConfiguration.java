package pl.training.workshop.m2.s02_two_hats;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Plik {@code carriers.properties} utrzymywany przez administratorów sklepu: kod przewoźnika -> prosta nazwa
 * klasy formatującej link śledzenia (szukana w pakiecie kalkulatora). Nie zmieniaj.
 *
 * <p>Na produkcji to plik na serwerze. W scenie jest tekstem w kodzie, żeby ten sam plik obsługiwał każdy
 * wariant. Najważniejsze jest to, że dla IDE to zwykły napis: polecenie „Rename” klasy
 * {@code CourierTracking} go nie poprawi (slajd 2.2, „Automatyczne refaktoryzacje i ich granice”).
 */
public final class CarrierConfiguration {
    public static final String CARRIERS_PROPERTIES = """
            # kod przewoźnika = klasa linku śledzenia
            COURIER=CourierTracking
            EXPRESS=ExpressTracking
            PICKUP_POINT=PickupPointTracking
            """;

    private CarrierConfiguration() {
    }

    public static Properties load() {
        var properties = new Properties();
        try {
            properties.load(new StringReader(CARRIERS_PROPERTIES));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return properties;
    }
}
