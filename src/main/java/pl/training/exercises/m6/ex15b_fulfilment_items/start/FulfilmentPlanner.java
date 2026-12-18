package pl.training.exercises.m6.ex15b_fulfilment_items.start;

import java.util.List;

import pl.training.exercises.m6.ex15b_fulfilment_items.CartEntry;
import pl.training.exercises.m6.ex15b_fulfilment_items.Fulfilment;

/**
 * Start: obie operacje sprawdzają klasę pozycji łańcuchem {@code instanceof}.
 * Nowy rodzaj (np. subskrypcja) trzeba dopisać w dwóch miejscach, a pominięcie wyjdzie dopiero przy zamówieniu.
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
        if (item instanceof PhysicalProduct product) {
            // opakowanie liczone na linię, także przy zerowej ilości (tak działa magazyn)
            return product.quantity() * product.unitWeightGrams() + PACKAGING_GRAMS;
        }
        if (item instanceof DigitalDownload) {
            return 0;
        }
        if (item instanceof ServiceBooking) {
            return 0;
        }
        throw new IllegalArgumentException("unknown cart item: " + item);
    }

    String fulfilmentChannel(CartItem item) {
        if (item instanceof ServiceBooking booking && booking.atCustomerAddress()) {
            return "TECHNICIAN";
        }
        if (item instanceof PhysicalProduct) {
            return "WAREHOUSE";
        }
        if (item instanceof DigitalDownload) {
            return "EMAIL";
        }
        if (item instanceof ServiceBooking) {
            return "CALENDAR";
        }
        throw new IllegalArgumentException("unknown cart item: " + item);
    }

    private static CartItem toItem(CartEntry entry) {
        return switch (entry.kind()) {
            case PHYSICAL -> new PhysicalProduct(entry.sku(), entry.quantity(), entry.unitWeightGrams());
            case DIGITAL -> new DigitalDownload(entry.sku());
            case SERVICE -> new ServiceBooking(entry.sku(), entry.atCustomerAddress());
        };
    }
}
