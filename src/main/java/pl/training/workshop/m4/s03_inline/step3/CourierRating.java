package pl.training.workshop.m4.s03_inline.step3;

import pl.training.workshop.m4.s03_inline.Courier;
import pl.training.workshop.m4.s03_inline.Delivery;
import pl.training.workshop.m4.s03_inline.RatingPolicy;

/**
 * Krok 2: prywatne pośrednictwo {@code isLate} wklejone (⌥⌘N). Treść {@code delivery.isLate()} mówi to samo
 * co nazwa, a metoda prywatna nie może być nadpisana.
 *
 * <p>{@code tooManyLateDeliveries} zostaje: jest nadpisana w {@link ExpressCourierRating}. Wklejenie wersji
 * bazowej sprawiłoby, że kurierzy ekspresowi byliby oceniani progiem bazowym.
 */
public class CourierRating implements RatingPolicy {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierRating() {
    }

    @Override
    public int rating(Courier courier) {
        int lateDeliveries = 0;
        for (Delivery delivery : courier.deliveries()) {
            if (delivery.isLate()) {
                lateDeliveries++;
            }
        }
        return tooManyLateDeliveries(lateDeliveries) ? 2 : 1;
    }

    /** Ile spóźnień w miesiącu to za dużo. Kurierzy ekspresowi mają ostrzejszy próg. */
    protected boolean tooManyLateDeliveries(int lateDeliveries) {
        return lateDeliveries > 5;
    }
}
