package pl.training.exercises.m6.ex15b_fulfilment_items.solution;

import java.util.List;

import pl.training.exercises.m6.ex15b_fulfilment_items.CartEntry;
import pl.training.exercises.m6.ex15b_fulfilment_items.Fulfilment;

/**
 * Rozwiązanie: {@code sealed} i wyczerpujące wyrażenia {@code switch} bez {@code default}.
 * Na Javie starszej niż 21 ten sam efekt da Odwiedzający ({@code accept} + {@code CartItemVisitor<R>}).
 */
public class FulfilmentPlanner implements Fulfilment {
    static final int PACKAGING_GRAMS = 50;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public FulfilmentPlanner() {
    }

    @Override
    public int shippingWeight(CartEntry entry) {
        return shippingWeight(toItem(entry));
    }

    @Override
    public String fulfilmentChannel(CartEntry entry) {
        return fulfilmentChannel(toItem(entry));
    }

    @Override
    public String plan(List<CartEntry> entries) {
        StringBuilder out = new StringBuilder();
        int total = 0;
        for (CartEntry entry : entries) {
            CartItem item = toItem(entry);
            int weight = shippingWeight(item);
            out.append(item.sku()).append(" -> ").append(fulfilmentChannel(item))
                    .append(" (").append(weight).append(" g)\n");
            total += weight;
        }
        return out.append("RAZEM: ").append(total).append(" g").toString();
    }

    int shippingWeight(CartItem item) {
        return switch (item) {
            // opakowanie liczone na linię, także przy zerowej ilości (tak działa magazyn)
            case PhysicalProduct product -> product.quantity() * product.unitWeightGrams() + PACKAGING_GRAMS;
            case DigitalDownload download -> 0;
            case ServiceBooking booking -> 0;
        };
    }

    String fulfilmentChannel(CartItem item) {
        return switch (item) {
            case PhysicalProduct product -> "WAREHOUSE";
            case DigitalDownload download -> "EMAIL";
            // przypadek ze strażnikiem musi być PRZED ogólnym - w łańcuchu instanceof o tym decydowała kolejność
            case ServiceBooking booking when booking.atCustomerAddress() -> "TECHNICIAN";
            case ServiceBooking booking -> "CALENDAR";
        };
    }

    private static CartItem toItem(CartEntry entry) {
        return switch (entry.kind()) {
            case PHYSICAL -> new PhysicalProduct(entry.sku(), entry.quantity(), entry.unitWeightGrams());
            case DIGITAL -> new DigitalDownload(entry.sku());
            case SERVICE -> new ServiceBooking(entry.sku(), entry.atCustomerAddress());
        };
    }
}
