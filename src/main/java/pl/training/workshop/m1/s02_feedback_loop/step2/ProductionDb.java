package pl.training.workshop.m1.s02_feedback_loop.step2;

import java.util.List;

/**
 * Dostęp do bazy produkcyjnej. Połączenie działa tylko z sieci produkcyjnej, więc na komputerze programisty
 * i w testach {@link #connect()} zawsze zgłasza wyjątek - tak jak w prawdziwym systemie bez szwu (punkt 3).
 */
final class ProductionDb {

    private ProductionDb() {
    }

    static ProductionDb connect() {
        throw new IllegalStateException(
                "ProductionDb: brak połączenia z jdbc:oracle:thin:@prod-db:1521/SHOP (tylko sieć produkcyjna)");
    }

    List<Object[]> query(String sql, Object... params) {
        throw new UnsupportedOperationException(sql);
    }

    void update(String sql, Object... params) {
        throw new UnsupportedOperationException(sql);
    }
}
