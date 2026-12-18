package pl.training.workshop.m2.s04_test_pyramid;

import java.util.List;

/**
 * Zapis zamówień. Implementacja plikowa pojawia się w kroku 3 ({@code CsvOrderRepository}) i ma test
 * integracyjny z prawdziwym plikiem: format pliku czyta dział księgowości. Nie zmieniaj.
 */
public interface OrderRepository {
    void save(PlacedOrder order);

    List<PlacedOrder> findAll();
}
