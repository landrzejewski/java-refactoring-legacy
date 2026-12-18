package pl.training.workshop.m6.s17_singleton.step3;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: enum z kroku 2 bez zmian w logice, ale implementuje {@link Tariff}.
 *
 * <p>Cennik standardowy jest teraz domyślną, nie jedyną implementacją kontraktu. Jedna instancja
 * zostaje (cennik dalej powstaje raz), ale {@code TicketDesk} już o tym nie wie - dostaje
 * {@link Tariff} przez konstruktor.
 *
 * <p>Co zostaje na później (pełne Inline Singleton ze slajdu 6.14): pole {@code INSTANCE} jest
 * nadal publiczne, a jedynym miejscem, które go używa, jest bezargumentowy konstruktor
 * {@code TicketDesk}. W aplikacji z korzeniem kompozycji (miejscem, gdzie składa się obiekty)
 * cennik tworzy się tam raz i przekazuje kasom; wtedy {@code INSTANCE} i stary konstruktor
 * można usunąć. W tej scenie zostają, bo z bezargumentowego konstruktora korzystają dotychczasowi
 * klienci i testy.
 */
public enum PriceList implements Tariff {
    INSTANCE;

    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";

    private final Map<String, Money> prices;

    PriceList() {
        Map<String, Money> parsed = new HashMap<>();
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            parsed.put(pair[0], Money.of(pair[1]));
        }
        prices = Map.copyOf(parsed);
    }

    @Override
    public Money basePrice(String format) {
        Money price = prices.get(format);
        if (price == null) {
            throw new IllegalArgumentException("unknown format: " + format);
        }
        return price;
    }
}
