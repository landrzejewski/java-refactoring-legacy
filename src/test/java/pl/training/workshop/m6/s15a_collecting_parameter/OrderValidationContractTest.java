package pl.training.workshop.m6.s15a_collecting_parameter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Wynik walidacji zapisany PRZED wprowadzeniem parametru zbierającego. Każdy wariant (start, step1...) musi dać
 * dokładnie ten sam tekst: te same komunikaty, ta sama kolejność, ten sam separator, ten sam wyjątek.
 */
abstract class OrderValidationContractTest {
    static final Customer JAN = new Customer("C1", "jan@example.com");
    static final List<OrderLine> BOOK_AND_MUG = List.of(new OrderLine("BOOK-1", 1), new OrderLine("MUG-1", 2));
    static final Address WARSAW = new Address("Marszałkowska 1", "00-950");

    /** Hook wariantu: walidator danego kroku. */
    protected abstract OrderValidation newValidator();

    private String validate(Order order) {
        return newValidator().validate(order);
    }

    @Nested
    @DisplayName("wynik tekstowy")
    class Summary {
        @Test
        @DisplayName("poprawne zamówienie daje OK")
        void validOrderIsOk() {
            assertEquals("OK", validate(new Order(JAN, BOOK_AND_MUG, WARSAW)));
        }

        /** Łapie: zostawienie obcinania w metodzie głównej po przejściu na listę ("no lin" zamiast "no lines"). */
        @Test
        @DisplayName("pojedynczy błąd bez końcowego separatora")
        void singleErrorWithoutTrailingSeparator() {
            assertEquals("no lines", validate(new Order(JAN, List.of(), WARSAW)));
        }

        /** Łapie: zmianę kolejności wywołań metod pomocniczych albo inny separator w {@code summary()}. */
        @Test
        @DisplayName("kilka błędów: dokładny tekst i kolejność klient, pozycje, adres")
        void severalErrorsInFixedOrder() {
            assertEquals("no customer, no lines, no address", validate(new Order(null, List.of(), null)));
        }

        @Test
        @DisplayName("niepoprawny e-mail podaje wartość, także null")
        void invalidEmailShowsValue() {
            assertEquals("invalid email jan.example.com", validate(new Order(new Customer("C1", "jan.example.com"), BOOK_AND_MUG, WARSAW)));
            assertEquals("invalid email null", validate(new Order(new Customer("C1", null), BOOK_AND_MUG, WARSAW)));
        }

        /** Łapie: {@code checkLines}, które po przejściu na parametr dopisuje tylko pierwszy błąd albo skleja je w jeden. */
        @Test
        @DisplayName("każda zła pozycja to osobny błąd, w kolejności pozycji")
        void everyBadLineIsReported() {
            List<OrderLine> lines = List.of(new OrderLine("BOOK-1", 0), new OrderLine("MUG-1", 1), new OrderLine("CABLE-1", -2));
            assertEquals("bad quantity 0 for BOOK-1, bad quantity -2 for CABLE-1", validate(new Order(JAN, lines, WARSAW)));
        }

        @Test
        @DisplayName("błędy z różnych metod łączą się w jedną listę")
        void errorsFromAllChecksAreJoined() {
            Order order = new Order(null, List.of(new OrderLine("MUG-1", 0)), new Address(" ", "00-950"));
            assertEquals("no customer, bad quantity 0 for MUG-1, no street", validate(order));
        }
    }

    @Nested
    @DisplayName("wyjątek w połowie i właściciel parametru")
    class Ownership {
        /**
         * Łapie: „ulepszenie” polegające na łapaniu wyjątku i dopisaniu go do błędów. Start nie zwraca wtedy
         * wyniku, tylko rzuca - mimo że wcześniejsze metody znalazły już błędy.
         */
        @Test
        @DisplayName("błędny kod pocztowy: wyjątek propaguje, nawet gdy wcześniej znaleziono błędy")
        void malformedPostalCodePropagates() {
            Order order = new Order(null, List.of(), new Address("Marszałkowska 1", "00950"));
            var error = assertThrows(IllegalArgumentException.class, () -> validate(order));
            assertEquals("malformed postal code: 00950", error.getMessage());
        }

        /** Łapie: parametr zbierający jako pole walidatora zamiast obiektu tworzonego w {@code validate}. */
        @Test
        @DisplayName("ten sam walidator użyty dwa razy nie przenosi błędów między zamówieniami")
        void validatorCanBeReused() {
            OrderValidation validator = newValidator();
            assertEquals("no customer", validator.validate(new Order(null, BOOK_AND_MUG, WARSAW)));
            assertEquals("OK", validator.validate(new Order(JAN, BOOK_AND_MUG, WARSAW)));
        }

        /** Łapie: to samo po wyjątku - błędy z przerwanej walidacji nie mogą wyciec do następnej. */
        @Test
        @DisplayName("po wyjątku następna walidacja zaczyna od zera")
        void nothingLeaksAfterException() {
            OrderValidation validator = newValidator();
            assertThrows(IllegalArgumentException.class,
                    () -> validator.validate(new Order(null, List.of(), new Address("Marszałkowska 1", "xx"))));
            assertEquals("OK", validator.validate(new Order(JAN, BOOK_AND_MUG, WARSAW)));
        }
    }
}
