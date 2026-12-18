package pl.training.workshop.m8.s04_shadowlimits.step3;

import pl.training.workshop.m8.s04_shadowlimits.BookingRequest;

/**
 * Krok 3: nowa ścieżka = plan (czysty) + wykonanie planu na porcie efektów (imperatywna powłoka).
 * <p>
 * Co się zmieniło: {@code book} pobiera plan z {@link BookingPlanner}, wykonuje jego efekty na
 * porcie i zwraca odpowiedź z planu; stałe cen przeniosły się do planera. Co bez zmian: efekty
 * i odpowiedź, gdy ta klasa działa z prawdziwym adapterem. Używa jej tylko ścieżka
 * autorytatywna, czyli po przełączeniu na nowy kod - nigdy cień.
 */
public final class NewBookingFlow {
    private final BookingPlanner planner = new BookingPlanner();
    private final Effects effects;

    public NewBookingFlow(Effects effects) {
        this.effects = effects;
    }

    public String book(BookingRequest request) {
        BookingPlan plan = planner.plan(request);
        plan.effects().forEach(effect -> effect.applyTo(effects));
        return plan.result();
    }
}
