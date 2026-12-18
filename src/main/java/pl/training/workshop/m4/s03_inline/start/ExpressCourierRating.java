package pl.training.workshop.m4.s03_inline.start;

/** Kurierzy ekspresowi: więcej niż dwa spóźnienia w miesiącu to już za dużo. */
public class ExpressCourierRating extends CourierRating {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ExpressCourierRating() {
    }

    @Override
    protected boolean tooManyLateDeliveries(int lateDeliveries) {
        return lateDeliveries > 2;
    }
}
