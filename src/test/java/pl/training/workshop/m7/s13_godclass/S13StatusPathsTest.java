package pl.training.workshop.m7.s13_godclass;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/**
 * Uzupełnienie golden mastera: ścieżki statusów, których "jeden dzień kina" nie odwiedza.
 * Krok 3 zamienia każdy odczyt b[7] na Booking.status(), więc pomyłka w gałęzi
 * "already used", "cancelled" albo w anulowaniu nieopłaconej rezerwacji musi być widoczna.
 */
final class S13StatusPathsTest {
    static final String EXPECTED = """
            book: B1 B2
            use b1: OK
            pay b1 used: ERROR: already used
            cancel b1 used: ERROR: cannot cancel
            cancel b2 new: REFUND 0.00
            pay b2 cancelled: ERROR: cancelled
            use b2 cancelled: ERROR: not paid
            no booking: ERROR: no booking | ERROR: no booking | ERROR: no booking
            free S1: 119
            MAIL to=anna@kino.pl subject=Rezerwacja B1 body=Film: Diuna, miejsca: A1, do zaplaty: 40.00
            MAIL to=jan@kino.pl subject=Rezerwacja B2 body=Film: Diuna, miejsca: B1, do zaplaty: 40.00
            MAIL to=anna@kino.pl subject=Bilety B1 body=Oplacono 40.00, punkty: +4
            MAIL to=jan@kino.pl subject=Anulowano B2 body=Zwrot: 0.00
            CHARGED 4111111111111111 40.00
            """;

    @TestFactory
    Stream<DynamicTest> everyStepKeepsTheRareStatusPaths() {
        return Scene.<String, String>variants()
                .variant("start", day -> run(new pl.training.workshop.m7.s13_godclass.start.Driver()))
                .variant("step1", day -> run(new pl.training.workshop.m7.s13_godclass.step1.Driver()))
                .variant("step2", day -> run(new pl.training.workshop.m7.s13_godclass.step2.Driver()))
                .variant("step3", day -> run(new pl.training.workshop.m7.s13_godclass.step3.Driver()))
                .variant("step4", day -> run(new pl.training.workshop.m7.s13_godclass.step4.Driver()))
                .expect("wykorzystana, anulowana i nieznana rezerwacja", "2026-03-09", EXPECTED)
                .tests();
    }

    static String run(CinemaUnderTest cinema) {
        cinema.reset();
        List<String> log = new ArrayList<>();
        cinema.clock(() -> LocalDateTime.of(2026, 3, 9, 9, 0));
        try {
            cinema.addScreening("S1", "Diuna", 3, LocalDateTime.of(2026, 3, 10, 20, 0), 12, 10, 10);
            String b1 = cinema.book("S1", "anna@kino.pl", null,
                    new String[] {"A1"}, new String[] {"N"}, false, false);
            String b2 = cinema.book("S1", "jan@kino.pl", null,
                    new String[] {"B1"}, new String[] {"N"}, false, false);
            log.add("book: " + b1 + " " + b2);
            cinema.pay(b1, "4111111111111111");
            log.add("use b1: " + cinema.use(b1));
            log.add("pay b1 used: " + cinema.pay(b1, "4111111111111111"));
            log.add("cancel b1 used: " + cinema.cancel(b1));
            log.add("cancel b2 new: " + cinema.cancel(b2));
            log.add("pay b2 cancelled: " + cinema.pay(b2, "4111111111111111"));
            log.add("use b2 cancelled: " + cinema.use(b2));
            log.add("no booking: " + cinema.pay("B9", "4111111111111111") + " | " + cinema.cancel("B9")
                    + " | " + cinema.use("B9"));
            log.add("free S1: " + cinema.freeSeats("S1").size());
            log.addAll(cinema.sentMessages());
            log.addAll(cinema.gatewayOperations());
            return String.join("\n", log) + "\n";
        } finally {
            cinema.clock(LocalDateTime::now);
            cinema.reset();
        }
    }
}
