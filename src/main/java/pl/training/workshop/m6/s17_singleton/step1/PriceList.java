package pl.training.workshop.m6.s17_singleton.step1;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: Limit Instantiation with Singleton w formie klasycznej (Gamma i in.).
 *
 * <p>Co się zmieniło: konstruktor jest prywatny, jedyna instancja siedzi w polu
 * {@code static final INSTANCE}, a klienci dostają ją przez {@link #getInstance()}. Licznik
 * pomiarowy zniknął, bo spełnił swoje zadanie - wiemy, że instancje były tworzone przy każdej
 * wycenie i że są równoważne.
 *
 * <p>Instancja powstaje przy inicjalizacji klasy (wczesna inicjalizacja). JVM wykonuje ją raz i
 * bezpiecznie wątkowo, więc nie potrzeba leniwego tworzenia z podwójnym sprawdzaniem.
 *
 * <p>Dlaczego to bezpieczne: obiekt jest niezmienny, więc współdzielenie jednej instancji nie
 * zmienia żadnej wyceny. Gdyby cennik miał stan zmieniany w czasie działania (promocje, cache),
 * jedna wspólna instancja połączyłaby ze sobą wszystkich klientów i wszystkie testy.
 *
 * <p>Koszt: {@code PriceList.getInstance()} to globalny punkt dostępu. Zależność klienta od
 * cennika nadal jest ukryta w treści metody. Na następny krok zostaje bezpieczniejsza forma
 * singletona, a na krok 3 pozbycie się globalnego dostępu.
 */
public final class PriceList {
    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";
    private static final PriceList INSTANCE = new PriceList();

    private final Map<String, Money> prices = new HashMap<>();

    private PriceList() {
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            prices.put(pair[0], Money.of(pair[1]));
        }
    }

    public static PriceList getInstance() {
        return INSTANCE;
    }

    public Money basePrice(String format) {
        Money price = prices.get(format);
        if (price == null) {
            throw new IllegalArgumentException("unknown format: " + format);
        }
        return price;
    }
}
