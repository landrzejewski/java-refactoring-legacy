package pl.training.workshop.m9.s05_domainevents;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/** Bez awarii, po dostarczeniu zdarzeń, każdy wariant kończy w tym samym stanie. */
final class S05EquivalenceTest {
    private static Function<List<String>, String> of(Function<Faults, CinemaApi> app) {
        return commands -> {
            CinemaApi cinema = app.apply(new Faults());
            var log = new StringBuilder();
            for (String command : commands) {
                String[] parts = command.split(" ");
                log.append(parts[0].equals("book") ? cinema.book("anna@kino.pl", Integer.parseInt(parts[1]))
                        : cinema.pay(parts[1])).append(" | ");
            }
            cinema.deliverEvents();
            return log + "points " + cinema.points("anna@kino.pl") + " | " + cinema.mails() + " | "
                    + cinema.cardCharges();
        };
    }

    @TestFactory
    Stream<DynamicTest> everyStepEndsInTheSameState() {
        return Scene.<List<String>, String>variants()
                .variant("start", of(pl.training.workshop.m9.s05_domainevents.start.CinemaApp::new))
                .variant("step1", of(pl.training.workshop.m9.s05_domainevents.step1.CinemaApp::new))
                .variant("step2", of(pl.training.workshop.m9.s05_domainevents.step2.CinemaApp::new))
                .variant("step3", of(pl.training.workshop.m9.s05_domainevents.step3.CinemaApp::new))
                .expect("jedna płatność", List.of("book 80", "pay B1"),
                        "B1 | PAID 80 | points 8 | [anna@kino.pl: bilety B1] | [B1 80]")
                .expect("dwie płatności", List.of("book 80", "book 45", "pay B2", "pay B1"),
                        "B1 | B2 | PAID 45 | PAID 80 | points 12 | "
                                + "[anna@kino.pl: bilety B2, anna@kino.pl: bilety B1] | [B2 45, B1 80]")
                .expect("druga płatność za to samo jest odrzucana", List.of("book 80", "pay B1", "pay B1"),
                        "B1 | PAID 80 | ERROR: PAID | points 8 | [anna@kino.pl: bilety B1] | [B1 80]")
                .expect("sama rezerwacja nie wywołuje skutków", List.of("book 80"), "B1 | points 0 | [] | []")
                .tests();
    }
}
