package pl.training.workshop.m8.s01a_branch_by_abstraction.step2;

import java.math.BigDecimal;
import java.util.Properties;

import pl.training.workshop.m8.s01a_branch_by_abstraction.Cart;
import pl.training.workshop.m8.s01a_branch_by_abstraction.CartLine;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Checkout;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Quote;

/**
 * Krok 2: nowa implementacja {@link RulesShippingFee} i przełącznik {@code shipping.engine} ustawiony
 * domyślnie na {@code LEGACY}. Kod nowego cennika jest wdrożony, ale nie wydany: bez zmiany konfiguracji
 * klienci widzą stare ceny, a powrót z RULES na LEGACY to zmiana konfiguracji, nie scalanie gałęzi.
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
        // przełącznik: jedno miejsce wyboru implementacji, domyślnie stara ścieżka (wdrożenie to jeszcze nie wydanie)
        this.shippingFee = switch (ShippingEngine.valueOf(config.getProperty("shipping.engine", "LEGACY"))) {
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
