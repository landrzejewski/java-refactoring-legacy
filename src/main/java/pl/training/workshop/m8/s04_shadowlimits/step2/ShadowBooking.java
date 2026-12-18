package pl.training.workshop.m8.s04_shadowlimits.step2;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m8.s04_shadowlimits.BookingRequest;
import pl.training.workshop.m8.s04_shadowlimits.Infrastructure;

/**
 * Krok 2: w cieniu kandydat dostaje {@link RecordingEffects} zamiast prawdziwych efektów.
 * <p>
 * Co się zmieniło: kandydat jest tworzony przy każdym wywołaniu z nową nagrywarką; przed i po
 * wywołaniu legacy odczytujemy dziennik infrastruktury, żeby wyciąć efekty legacy; metoda
 * {@code compare} porównuje osobno wynik i listę efektów. Co bez zmian: odpowiedź dla klienta.
 * <p>
 * Efekt: klient dostaje jeden mail i jedno obciążenie, a cień znajduje różnicę w treści maila
 * (kandydat pisze 50.00 zamiast 54.00), której porównanie samego wyniku nie widziało.
 * Słabość: nadal trzeba pamiętać, żeby w cieniu podać nagrywarkę. Krok 3 zabiera tę możliwość błędu.
 */
public final class ShadowBooking {
    private final Infrastructure infra;
    private final LegacyBookingFlow legacy;
    private final List<String> divergences = new ArrayList<>();

    public ShadowBooking(Infrastructure infra) {
        this.infra = infra;
        this.legacy = new LegacyBookingFlow(infra);
    }

    public String book(BookingRequest request) {
        int before = infra.log().size();
        String result = legacy.book(request);
        List<String> legacyEffects = infra.log().subList(before, infra.log().size()); // tylko wpisy tej rezerwacji
        try {
            RecordingEffects recorder = new RecordingEffects();
            String shadow = new NewBookingFlow(recorder).book(request); // nic nie wysyła, tylko nagrywa
            compare("wynik", List.of(result), List.of(shadow));
            compare("efekty", legacyEffects, recorder.recorded());
        } catch (RuntimeException failure) {
            divergences.add("kandydat: " + failure.getMessage());
        }
        return result;
    }

    private void compare(String what, List<String> legacyValues, List<String> candidateValues) {
        for (int i = 0; i < Math.max(legacyValues.size(), candidateValues.size()); i++) {
            String legacyValue = i < legacyValues.size() ? legacyValues.get(i) : "-";
            String candidateValue = i < candidateValues.size() ? candidateValues.get(i) : "-";
            if (!legacyValue.equals(candidateValue)) {
                divergences.add(what + " legacy: " + legacyValue + " | kandydat: " + candidateValue);
            }
        }
    }

    public List<String> divergences() {
        return List.copyOf(divergences);
    }
}
