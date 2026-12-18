package pl.training.exercises.m4.ex09_return_eligibility.start;

import java.time.LocalDateTime;

/** Etykieta zwrotna dla kuriera. Nie zmieniaj konstruktora. */
public class ReturnLabelService {

    public ReturnLabelService() {
    }

    public String label(ReturnItem item, LocalDateTime now) {
        if (item.deliveredAt() != null && item.deliveredAt().plusDays(30).isAfter(now) && !item.isHygieneOpened()) {
            return "ETYKIETA ZWROTU " + item.sku();
        }
        return "BRAK ZWROTU " + item.sku();
    }
}
