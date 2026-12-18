package pl.training.exercises.m4.ex09_return_eligibility.start;

import java.time.LocalDateTime;

/** Formularz zwrotu: czy pokazać klientowi przycisk „Zwróć”. Nie zmieniaj konstruktora. */
public class ReturnDesk {

    public ReturnDesk() {
    }

    public boolean canReturn(ReturnItem item, LocalDateTime now) {
        return item.deliveredAt() != null
                && item.deliveredAt().plusDays(30).isAfter(now)
                && !item.isHygieneOpened();
    }
}
