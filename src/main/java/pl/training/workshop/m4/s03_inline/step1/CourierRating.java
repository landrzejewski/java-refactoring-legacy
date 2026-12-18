package pl.training.workshop.m4.s03_inline.step1;

import pl.training.workshop.m4.s03_inline.Courier;
import pl.training.workshop.m4.s03_inline.Delivery;
import pl.training.workshop.m4.s03_inline.RatingPolicy;

/**
 * Start: ocena kuriera, odpowiednik {@code rating(Driver)} ze slajdu 4.3.
 *
 * <p>{@code isLate} to prywatne pośrednictwo bez treści. {@code tooManyLateDeliveries} wygląda podobnie,
 * ale jest chroniona i nadpisana w {@link ExpressCourierRating}.
 */
public class CourierRating implements RatingPolicy {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierRating() {
    }

    @Override
    public int rating(Courier courier) {
        int lateDeliveries = 0;
        for (Delivery delivery : courier.deliveries()) {
            if (isLate(delivery)) {
                lateDeliveries++;
            }
        }
        return tooManyLateDeliveries(lateDeliveries) ? 2 : 1;
    }

    private boolean isLate(Delivery delivery) {
        return delivery.isLate();
    }

    /** Ile spóźnień w miesiącu to za dużo. Kurierzy ekspresowi mają ostrzejszy próg. */
    protected boolean tooManyLateDeliveries(int lateDeliveries) {
        return lateDeliveries > 5;
    }
}
