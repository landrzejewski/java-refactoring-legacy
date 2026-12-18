package pl.training.workshop.m8.s01_branchbyabstraction.start;

import java.util.Locale;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;
import pl.training.workshop.m8.s01_branchbyabstraction.Screening;

/**
 * Start: cennik skopiowany z {@code CinemaManager.book()} jest wpleciony w potwierdzenie rezerwacji.
 * <p>
 * Co jest nie tak:
 * <ul>
 *   <li>metoda {@code confirm} robi dwie rzeczy naraz: liczy kwotę i składa tekst potwierdzenia;</li>
 *   <li>kwoty są w {@code double}, a format (1, 2, 3) i typ biletu ("S", "E", "C") to magiczne kody;</li>
 *   <li>nie ma szwu, czyli miejsca, w którym dałoby się podstawić inny cennik bez edycji tej metody.</li>
 * </ul>
 * Dlaczego to boli: zespół ma gotowy pomysł na nowy cennik (Money, nazwane reguły), ale żeby go
 * wpiąć, trzeba by przepisać {@code confirm} w jednym dużym kroku albo trzymać nowy kod na długiej
 * gałęzi w Git, która rozjedzie się z resztą zespołu. Obie drogi są ryzykowne.
 * <p>
 * Gdzie patrzeć: od pierwszej linii {@code confirm} do wyliczenia {@code total} - to cała wiedza
 * o cenach. Ostatnia instrukcja to już tylko formatowanie odpowiedzi.
 */
public final class BookingService {
    public String confirm(BookingRequest request) {
        Screening s = request.screening();
        double sum = 0; // kwoty w double - zaokrąglenie dopiero na samym końcu
        for (int i = 0; i < request.seats().size(); i++) {
            double p = 0;
            int f = s.format(); // 1 = 2D, 2 = 3D, 3 = IMAX; nieznany kod daje cenę 0
            if (f == 1) {
                p = 25.00;
            } else if (f == 2) {
                p = 32.00;
            } else if (f == 3) {
                p = 40.00;
            }
            String type = request.types().get(i);
            if (type.equals("S")) {
                p = p - p * 0.25;
            } else if (type.equals("E")) {
                p = p - p * 0.30;
            } else if (type.equals("C")) {
                p = p - p * 0.40;
            }
            if (s.start().getHour() < 12) {
                p = p - 5;
            }
            if (Integer.parseInt(request.seats().get(i).substring(1)) >= s.vipFromRow()) {
                p = p + 10;
            }
            if (f == 2 && !request.ownGlasses()) {
                p = p + 3;
            }
            sum = sum + p;
        }
        if (request.seats().size() >= 10) {
            sum = sum - sum * 0.10;
        }
        sum = Math.round(sum * 100) / 100.0; // jedno zaokrąglenie dla całej sumy
        double total = sum;
        if (request.web()) {
            total = total + 2.00 * request.seats().size();
        }
        // tu kończy się cennik, a zaczyna potwierdzenie - oba w jednej metodzie
        return s.title() + ": " + String.join(",", request.seats())
                + " - do zaplaty " + String.format(Locale.ROOT, "%.2f", total);
    }
}
