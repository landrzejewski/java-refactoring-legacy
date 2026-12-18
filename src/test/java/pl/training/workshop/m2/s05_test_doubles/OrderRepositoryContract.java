package pl.training.workshop.m2.s05_test_doubles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test kontraktowy repozytorium (slajd 2.5, „Nadmiar mocków...”): ten sam zestaw na fake'u
 * ({@link InMemoryOrderRepository}) i na prawdziwej implementacji ({@link FileOrderRepository}).
 * Fake, który przechodzi testy serwisu, ale zachowuje się inaczej niż plik, dawałby fałszywe poczucie
 * bezpieczeństwa: np. {@code HashMap.put} po cichu nadpisałby duplikat, który plik odrzuca.
 */
abstract class OrderRepositoryContract {
    protected abstract OrderRepository newRepository();

    private static Order order(String id, String total) {
        return new Order(new OrderId(id), "jan@example.com", new BigDecimal(total));
    }

    @Test
    @DisplayName("pierwszy identyfikator to ZAM-1, po zapisie ZAM-2")
    void sequentialIds() {
        OrderRepository repository = newRepository();
        assertEquals(new OrderId("ZAM-1"), repository.nextId());
        repository.save(order("ZAM-1", "123.00"));
        assertEquals(new OrderId("ZAM-2"), repository.nextId());
    }

    /** Na tym teście opiera się krok 2 sceny: mail może dostać kwotę z pamięci zamiast z ponownego odczytu. */
    @Test
    @DisplayName("find zwraca dokładnie zapisane zamówienie - ta sama kwota i skala (123.00, nie 123)")
    void findReturnsSavedOrder() {
        OrderRepository repository = newRepository();
        repository.save(order("ZAM-1", "123.00"));
        assertEquals(order("ZAM-1", "123.00"), repository.find(new OrderId("ZAM-1")));
    }

    @Test
    @DisplayName("nieznany identyfikator: null")
    void unknownIdIsNull() {
        assertNull(newRepository().find(new OrderId("ZAM-9")));
    }

    @Test
    @DisplayName("duplikat identyfikatora: DuplicateOrderException, pierwsze zamówienie bez zmian")
    void rejectsDuplicateId() {
        OrderRepository repository = newRepository();
        repository.save(order("ZAM-1", "123.00"));
        var error = assertThrows(DuplicateOrderException.class, () -> repository.save(order("ZAM-1", "1.00")));
        assertEquals("Order ZAM-1 already exists", error.getMessage());
        assertEquals(order("ZAM-1", "123.00"), repository.find(new OrderId("ZAM-1")));
    }
}
