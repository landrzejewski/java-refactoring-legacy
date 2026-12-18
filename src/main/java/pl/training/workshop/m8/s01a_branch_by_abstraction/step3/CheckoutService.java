package pl.training.workshop.m8.s01a_branch_by_abstraction.step3;

import java.math.BigDecimal;
import java.util.Properties;

import pl.training.workshop.m8.s01a_branch_by_abstraction.Cart;
import pl.training.workshop.m8.s01a_branch_by_abstraction.CartLine;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Checkout;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Quote;

/**
 * Krok 3: przełączenie. Domyślną wartością {@code shipping.engine} jest teraz {@code RULES}, więc klienci
 * widzą nowy cennik. {@code LEGACY} zostaje do końca okna wycofania: powrót do starych cen to jedna
 * wartość w konfiguracji. To świadoma zmiana zachowania - osobny commit i osobne testy obu trybów.
 */
public class CheckoutService implements Checkout {
    private final Properties config;
    private final ShippingFeeCalculator shippingFee;

    /**
     * Punkt wejścia używany przez testy – nie zmieniaj sygnatury.
     *
     * @param config konfiguracja sklepu (klucz -&gt; wartość), podawana z zewnątrz
     */
    public CheckoutService(Properties config) {
        this.config = config;
        // przełącznik: domyślnie nowa ścieżka (wydanie); LEGACY zostaje jako okno wycofania
        this.shippingFee = switch (ShippingEngine.valueOf(config.getProperty("shipping.engine", "RULES"))) {
            case LEGACY -> new LegacyShippingFee();   // dotychczasowy kod przeniesiony bez zmian
            case RULES -> new RulesShippingFee();     // nowa implementacja
        };
    }

    @Override
    public Quote quote(Cart cart) {
        BigDecimal items = BigDecimal.ZERO;
        int grams = 0;
        for (CartLine line : cart.lines()) {
            items = items.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
            grams += line.weightGrams() * line.quantity();
        }
        BigDecimal shipping = shippingFee.feeFor(new Shipment(items, grams, cart.express()));
        return new Quote(items, shipping, items.add(shipping));
    }
}
