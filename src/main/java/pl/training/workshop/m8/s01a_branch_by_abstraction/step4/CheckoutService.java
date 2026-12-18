package pl.training.workshop.m8.s01a_branch_by_abstraction.step4;

import java.math.BigDecimal;
import java.util.Properties;

import pl.training.workshop.m8.s01a_branch_by_abstraction.Cart;
import pl.training.workshop.m8.s01a_branch_by_abstraction.CartLine;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Checkout;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Quote;

/**
 * Krok 4: okno wycofania zamknięte, więc stara implementacja i przełącznik zniknęły. Migracja kończy się
 * dopiero teraz. Abstrakcja {@link ShippingFeeCalculator} zostaje jako szew dla testów i przyszłych zmian.
 * Klucz {@code shipping.engine} trzeba też usunąć z plików konfiguracji środowisk.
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
        this.shippingFee = new RulesShippingFee();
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
