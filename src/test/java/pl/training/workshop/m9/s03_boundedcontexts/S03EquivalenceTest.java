package pl.training.workshop.m9.s03_boundedcontexts;

import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/** Rozdzielenie modeli nie zmienia plakatu, ceny ani rozliczenia. */
final class S03EquivalenceTest {
    private static Function<String, String> of(CinemaApi cinema) {
        return query -> {
            String[] parts = query.split(" ");
            return switch (parts[0]) {
                case "poster" -> cinema.poster(parts[1]);
                case "price" -> cinema.ticketPrice(parts[1], Integer.parseInt(parts[2]));
                default -> cinema.settle(parts[1], parts[2]);
            };
        };
    }

    @TestFactory
    Stream<DynamicTest> everyStepBehavesTheSame() {
        return Scene.<String, String>variants()
                .variant("start", of(new pl.training.workshop.m9.s03_boundedcontexts.start.CinemaApp()))
                .variant("step1", of(new pl.training.workshop.m9.s03_boundedcontexts.step1.CinemaApp()))
                .variant("step2", of(new pl.training.workshop.m9.s03_boundedcontexts.step2.CinemaApp()))
                .variant("step3", of(new pl.training.workshop.m9.s03_boundedcontexts.step3.CinemaApp()))
                .expect("plakat zwykłego seansu", "poster S1", "Diuna, Sala 1, IMAX")
                .expect("plakat pokazu z gościem", "poster S2", "Kraina Lodu, Sala 2, 3D, spotkanie z gościem")
                .expect("cena miejsca zwykłego", "price S1 9", "40.00")
                .expect("cena miejsca VIP", "price S1 10", "50.00")
                .expect("pokaz z gościem ma dopłatę", "price S2 1", "37.00")
                .expect("pokaz z gościem, miejsce VIP", "price S2 7", "47.00")
                .expect("pierwszy tydzień: 50% dla dystrybutora", "settle S1 1000.00", "Warner: Dune 500.00")
                .expect("pokaz z gościem: 50% mimo drugiego tygodnia", "settle S2 1000.00", "Disney: Frozen 500.00")
                .expect("polski film bez tytułu oryginalnego", "settle S3 1000.00", "Filmoteka: Amator 350.00")
                .tests();
    }
}
