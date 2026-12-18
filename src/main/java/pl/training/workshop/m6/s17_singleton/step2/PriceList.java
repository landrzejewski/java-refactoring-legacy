package pl.training.workshop.m6.s17_singleton.step2;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: singleton jako jednoelementowy {@code enum} (zalecenie J. Blocha).
 *
 * <p>Co się zmieniło względem kroku 1: zamiast pola {@code INSTANCE}, prywatnego konstruktora i
 * {@code getInstance()} jest stała enuma {@link #INSTANCE}. JVM gwarantuje, że powstanie raz,
 * bezpiecznie wątkowo, i że nie da się jej skopiować przez serializację ani utworzyć drugiej
 * przez refleksję. Mapa cen jest teraz niemodyfikowalna ({@code Map.copyOf}), więc niezmienność
 * nie zależy już tylko od dyscypliny autora klasy.
 *
 * <p>Uwaga na słowo "jedna": to jedna instancja na moduł ładujący klasy ({@code ClassLoader}),
 * nie na cały proces. Serwer aplikacji z dwiema aplikacjami może mieć dwie.
 *
 * <p>Co zostało: globalny dostęp ({@code PriceList.INSTANCE}) i ukryta zależność w kliencie.
 */
public enum PriceList {
    INSTANCE;

    // stała czasu kompilacji - tylko taką statyczną wartość wolno czytać w konstruktorze enuma
    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";

    private final Map<String, Money> prices;

    PriceList() {
        Map<String, Money> parsed = new HashMap<>();
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            parsed.put(pair[0], Money.of(pair[1]));
        }
        prices = Map.copyOf(parsed); // niemodyfikowalna kopia - współdzielona instancja się nie zmieni
    }

    public Money basePrice(String format) {
        Money price = prices.get(format);
        if (price == null) {
            throw new IllegalArgumentException("unknown format: " + format);
        }
        return price;
    }
}
