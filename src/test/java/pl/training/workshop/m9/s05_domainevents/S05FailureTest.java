package pl.training.workshop.m9.s05_domainevents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Celowe różnice między krokami: co się dzieje, gdy program lojalnościowy albo proces dostarczający zawiedzie. */
final class S05FailureTest {
    private static final String ANNA = "anna@kino.pl";

    private final Faults faults = new Faults();

    @Test
    void step1ChargesTheCardAndLosesThePayment() {
        // ZASTANE, tak samo jak w start: karta obciążona, a rezerwacja nadal nieopłacona
        CinemaApi cinema = new pl.training.workshop.m9.s05_domainevents.step1.CinemaApp(faults);
        String booking = cinema.book(ANNA, 80);
        faults.loyaltyDown(true);

        assertThrows(IllegalStateException.class, () -> cinema.pay(booking));

        assertEquals(List.of("B1 80"), cinema.cardCharges());
        assertEquals("NEW", cinema.status(booking));
    }

    @Test
    void outboxSeparatesThePaymentFromTheLoyaltyFailure() {
        CinemaApi cinema = new pl.training.workshop.m9.s05_domainevents.step2.CinemaApp(faults);
        String booking = cinema.book(ANNA, 80);
        faults.loyaltyDown(true);

        assertEquals("PAID 80", cinema.pay(booking));
        cinema.deliverEvents();
        assertEquals("PAID", cinema.status(booking));
        assertEquals(0, cinema.points(ANNA));

        faults.loyaltyDown(false);
        cinema.deliverEvents();
        assertEquals(8, cinema.points(ANNA));
    }

    @Test
    void step2CountsPointsTwiceAfterRedelivery() {
        // ZASTANE w kroku 2: ponowne dostarczenie powtarza skutek
        assertEquals(16, pointsAfterCrash(new pl.training.workshop.m9.s05_domainevents.step2.CinemaApp(faults)));
    }

    @Test
    void step3IgnoresTheRepeatedEvent() {
        CinemaApi cinema = new pl.training.workshop.m9.s05_domainevents.step3.CinemaApp(faults);
        assertEquals(8, pointsAfterCrash(cinema));
        assertEquals(List.of("anna@kino.pl: bilety B1"), cinema.mails());
    }

    private int pointsAfterCrash(CinemaApi cinema) {
        cinema.pay(cinema.book(ANNA, 80));
        faults.crashBeforeMarking();
        cinema.deliverEvents();
        cinema.deliverEvents();
        return cinema.points(ANNA);
    }
}
