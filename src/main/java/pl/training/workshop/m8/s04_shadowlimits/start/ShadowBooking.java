package pl.training.workshop.m8.s04_shadowlimits.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m8.s04_shadowlimits.BookingRequest;
import pl.training.workshop.m8.s04_shadowlimits.Infrastructure;

/**
 * Start: tryb shadow "jak dla kalkulatora" (scena s03) zastosowany do ścieżki z efektami ubocznymi.
 * <p>
 * Co jest nie tak: wynik dla klienta pochodzi z legacy, ale kandydat dostaje tę samą
 * {@link Infrastructure}, więc też obciąża kartę, zapisuje wiersz i wysyła mail. Klient dostaje
 * dwa maile i dwa obciążenia. Cień porównuje tylko zwracany tekst, a ten jest zgodny, więc
 * {@link #divergences()} jest pusta - błąd w treści maila kandydata przechodzi niezauważony.
 * <p>
 * Podwójne wykonanie jest bezpieczne tylko dla czystych obliczeń.
 */
public final class ShadowBooking {
    private final LegacyBookingFlow legacy;
    private final NewBookingFlow candidate;
    private final List<String> divergences = new ArrayList<>();

    public ShadowBooking(Infrastructure infra) {
        this.legacy = new LegacyBookingFlow(infra);
        this.candidate = new NewBookingFlow(infra);
    }

    public String book(BookingRequest request) {
        String result = legacy.book(request);
        try {
            String shadow = candidate.book(request); // drugi mail i drugie obciążenie karty
            if (!shadow.equals(result)) {
                divergences.add("legacy: " + result + " | kandydat: " + shadow);
            }
        } catch (RuntimeException failure) {
            divergences.add("kandydat: " + failure.getMessage());
        }
        return result;
    }

    public List<String> divergences() {
        return List.copyOf(divergences);
    }
}
