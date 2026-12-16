package pl.training.workshop.m9.s02_tableownership;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/** Zmiana właściciela zapisu i odczytu nie zmienia wyników: każdy wariant przechodzi te same scenariusze. */
final class S02EquivalenceTest {
    private static Function<List<String>, String> of(Supplier<CinemaApi> app) {
        return commands -> {
            CinemaApi cinema = app.get();
            var log = new StringBuilder();
            for (String command : commands) {
                String[] parts = command.split(" ");
                log.append(switch (parts[0]) {
                    case "book" -> cinema.book("anna@kino.pl", Integer.parseInt(parts[1]));
                    case "pay" -> cinema.pay(parts[1]);
                    case "points" -> cinema.payWithPoints(parts[1]);
                    default -> throw new IllegalArgumentException(command);
                }).append(" | ");
            }
            return log + cinema.revenueReport() + " | anna=" + cinema.points("anna@kino.pl");
        };
    }

    @TestFactory
    Stream<DynamicTest> everyStepBehavesTheSame() {
        return Scene.<List<String>, String>variants()
                .variant("start", of(pl.training.workshop.m9.s02_tableownership.start.CinemaApp::new))
                .variant("step1", of(pl.training.workshop.m9.s02_tableownership.step1.CinemaApp::new))
                .variant("step2", of(pl.training.workshop.m9.s02_tableownership.step2.CinemaApp::new))
                .variant("step3", of(pl.training.workshop.m9.s02_tableownership.step3.CinemaApp::new))
                .expect("płatność nalicza punkty", List.of("book 80", "pay B1"),
                        "B1 | PAID 80 | 1 paid, revenue 80 | anna=8")
                .expect("nieopłacona rezerwacja nie wchodzi do raportu", List.of("book 80", "book 45", "pay B2"),
                        "B1 | B2 | PAID 45 | 1 paid, revenue 45 | anna=4")
                .expect("darmowy bilet zużywa punkty i ma kwotę 0",
                        List.of("book 120", "pay B1", "book 40", "points B2"),
                        "B1 | PAID 120 | B2 | PAID WITH POINTS | 2 paid, revenue 120 | anna=2")
                .expect("za mało punktów niczego nie zmienia",
                        List.of("book 80", "pay B1", "book 40", "points B2"),
                        "B1 | PAID 80 | B2 | ERROR: not enough points | 1 paid, revenue 80 | anna=8")
                .expect("nie można zapłacić dwa razy", List.of("book 80", "pay B1", "pay B1", "points B1"),
                        "B1 | PAID 80 | ERROR: PAID | ERROR: PAID | 1 paid, revenue 80 | anna=8")
                .tests();
    }
}
