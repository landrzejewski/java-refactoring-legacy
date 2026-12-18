package pl.training.workshop.m5.s04_extractsuperclass.step3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Krok 3 sceny s04: jedna pętla po wspólnym typie.
 *
 * Co się zmieniło: seanse i wynajmy trafiają do jednej listy {@code List<HallBooking>}, a pętla woła
 * {@code a.overlaps(b)}. Seanse są w liście przed wynajmami, więc pary dostają te same opisy
 * w tej samej kolejności co w trzech dawnych pętlach, a wynik i tak jest sortowany.
 * Sygnatura {@code conflicts(...)} się nie zmieniła, więc klienci planera niczego nie zauważyli.
 */
public final class HallPlanner {
    public List<String> conflicts(List<Screening> screenings, List<PrivateEvent> events) {
        // zmienione w kroku 3: jeden typ dla obu rodzajów rezerwacji
        List<HallBooking> bookings = new ArrayList<>(screenings);
        bookings.addAll(events);
        List<String> result = new ArrayList<>();
        for (int i = 0; i < bookings.size(); i++) {
            for (int j = i + 1; j < bookings.size(); j++) {
                HallBooking a = bookings.get(i);
                HallBooking b = bookings.get(j);
                if (a.overlaps(b)) {
                    result.add(a.name() + " x " + b.name());
                }
            }
        }
        Collections.sort(result);
        return result;
    }
}
