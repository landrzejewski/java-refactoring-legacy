package pl.training.workshop.m9.s04_aggregate;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/** Te same reguły miejsc w każdym wariancie i w obu kanałach sprzedaży. */
final class S04EquivalenceTest {
    private static Function<List<String>, String> of(Supplier<CinemaApi> app) {
        return commands -> {
            CinemaApi cinema = app.get();
            var log = new StringBuilder();
            for (String command : commands) {
                String[] parts = command.split(" ");
                log.append(switch (parts[0]) {
                    case "kasa" -> cinema.boxOffice(parts[1], Arrays.asList(parts[2].split(",")));
                    case "web" -> cinema.web(parts[1], Arrays.asList(parts[2].split(",")));
                    default -> cinema.cancel(parts[1]);
                }).append(" | ");
            }
            return log + String.join(",", cinema.takenSeats());
        };
    }

    @TestFactory
    Stream<DynamicTest> everyStepKeepsTheRules() {
        return Scene.<List<String>, String>variants()
                .variant("start", of(pl.training.workshop.m9.s04_aggregate.start.CinemaApp::new))
                .variant("step1", of(pl.training.workshop.m9.s04_aggregate.step1.CinemaApp::new))
                .variant("step2", of(pl.training.workshop.m9.s04_aggregate.step2.CinemaApp::new))
                .variant("step3", of(pl.training.workshop.m9.s04_aggregate.step3.CinemaApp::new))
                .expect("dwa kanały, różne miejsca", List.of("kasa anna A1,A2", "web jan B1"),
                        "R1 A1,A2 | R2 B1 | A1,A2,B1")
                .expect("kasa odmawia zajętego miejsca w całości", List.of("web jan B1", "kasa anna A1,B1"),
                        "R1 B1 | ERROR: seat taken B1 | B1")
                .expect("sklep odmawia zajętego miejsca w całości", List.of("kasa jan B1", "web anna A1,B1"),
                        "R1 B1 | ERROR: seat taken B1 | B1")
                .expect("miejsce spoza sali", List.of("kasa anna A1,E1", "web anna A1,A4"),
                        "ERROR: no such seat E1 | ERROR: no such seat A4 | ")
                .expect("limit 6 miejsc liczony przez oba kanały",
                        List.of("kasa anna A1,A2,A3,B1", "web anna B2,B3,C1", "web anna B2,B3"),
                        "R1 A1,A2,A3,B1 | ERROR: limit 6 seats | R3 B2,B3 | A1,A2,A3,B1,B2,B3")
                .expect("anulowanie zwalnia miejsca i limit",
                        List.of("kasa anna A1,A2,A3,B1,B2,B3", "anuluj R1", "web anna A1"),
                        "R1 A1,A2,A3,B1,B2,B3 | CANCELLED R1 | R2 A1 | A1")
                .expect("anulowanie nieznanej rezerwacji", List.of("anuluj R9"), "ERROR: no reservation R9 | ")
                .tests();
    }
}
