package pl.training.exercises.finale_returns;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Znacznik elementu przejściowego: fasady delegującej, przełącznika, adaptera starego API, kopii danych
 * na czas migracji. Lista kontrolna części 10: „stary kod, przełączniki i elementy przejściowe zostały
 * usunięte albo mają właściciela i termin usunięcia”.
 *
 * <p>Test {@code TransitionalElementsTest} czyta źródła ćwiczenia i wymaga, żeby każdy znacznik miał
 * niepusty {@link #owner()} i {@link #removeWhen()}, a każdy element {@code @Deprecated} był też oznaczony
 * tym znacznikiem. To narzędzie ćwiczenia, a nie część rozwiązania - nie zmieniaj go.
 *
 * <pre>{@code
 * @Transitional(owner = "zespół zwrotów", removeWhen = "portal przeszedł na Returns.quote (zadanie RET-42)")
 * @Deprecated
 * public class RefundQuoteService { ... }
 * }</pre>
 */
@Documented
@Retention(RetentionPolicy.SOURCE)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.FIELD})
public @interface Transitional {
    /** Zespół albo osoba odpowiedzialna za usunięcie elementu. */
    String owner();

    /** Sprawdzalny warunek usunięcia, np. „wszyscy klienci przełączeni na X” albo numer zadania z datą. */
    String removeWhen();
}
