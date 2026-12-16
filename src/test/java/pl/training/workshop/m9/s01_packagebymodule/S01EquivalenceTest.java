package pl.training.workshop.m9.s01_packagebymodule;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/** Przeniesienie klas między pakietami i wprowadzenie API modułów nie zmienia tego, co widzi klient. */
final class S01EquivalenceTest {
    record Purchase(String screeningId, String email, int tickets) {
    }

    private static Function<List<Purchase>, String> of(Supplier<CinemaApi> app) {
        return purchases -> {
            CinemaApi cinema = app.get();
            var log = new StringBuilder();
            purchases.forEach(p -> log.append(cinema.sell(p.screeningId(), p.email(), p.tickets())).append(" | "));
            return log + cinema.repertoire() + " | anna=" + cinema.points("anna@kino.pl");
        };
    }

    @TestFactory
    Stream<DynamicTest> everyStepBehavesTheSame() {
        return Scene.<List<Purchase>, String>variants()
                .variant("start", of(pl.training.workshop.m9.s01_packagebymodule.start.CinemaApp::new))
                .variant("step1", of(pl.training.workshop.m9.s01_packagebymodule.step1.CinemaApp::new))
                .variant("step2", of(pl.training.workshop.m9.s01_packagebymodule.step2.CinemaApp::new))
                .variant("step3", of(pl.training.workshop.m9.s01_packagebymodule.step3.CinemaApp::new))
                .expect("bez zakupów", List.of(), "Diuna 40.00 (12); Amator 25.00 (3) | anna=0")
                .expect("dwa zakupy sumują punkty",
                        List.of(new Purchase("S1", "anna@kino.pl", 2), new Purchase("S2", "anna@kino.pl", 1)),
                        "SOLD Diuna x2 80.00, points +8 | SOLD Amator x1 25.00, points +2 | "
                                + "Diuna 40.00 (10); Amator 25.00 (2) | anna=10")
                .expect("grupa 10 biletów dostaje 10% rabatu", List.of(new Purchase("S1", "anna@kino.pl", 10)),
                        "SOLD Diuna x10 360.00, points +36 | Diuna 40.00 (2); Amator 25.00 (3) | anna=36")
                .expect("brak miejsc niczego nie zmienia", List.of(new Purchase("S2", "anna@kino.pl", 4)),
                        "ERROR: only 3 seats left | Diuna 40.00 (12); Amator 25.00 (3) | anna=0")
                .expect("nieznany seans", List.of(new Purchase("S9", "anna@kino.pl", 1)),
                        "ERROR: no screening S9 | Diuna 40.00 (12); Amator 25.00 (3) | anna=0")
                .tests();
    }
}
