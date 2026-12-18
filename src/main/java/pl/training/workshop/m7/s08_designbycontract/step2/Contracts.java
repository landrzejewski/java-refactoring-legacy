package pl.training.workshop.m7.s08_designbycontract.step2;

/**
 * Jawne kontrole kontraktu (Design by Contract, Bertrand Meyer).
 *
 * require: warunek wstępny, czyli obowiązek klienta. Naruszenie to błąd w kodzie wywołującym,
 * dlatego IllegalArgumentException. ensure: warunek końcowy albo niezmiennik, czyli gwarancja
 * klasy. Naruszenie to błąd w implementacji, dlatego IllegalStateException.
 *
 * Dlaczego nie assert: assert działa tylko z opcją -ea, która w produkcji jest zwykle wyłączona.
 */
final class Contracts {
    private Contracts() {
    }

    static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    static void ensure(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
