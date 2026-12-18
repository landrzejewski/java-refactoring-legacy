package pl.training.exercises.m4.ex09_return_eligibility.solution;

import java.time.LocalDateTime;

/** Rozwiązanie: druga kopia warunku zastąpiona tą samą regułą - testy pokazały identyczne wyniki. */
public class ReturnLabelService {

    public ReturnLabelService() {
    }

    public String label(ReturnItem item, LocalDateTime now) {
        return (item.isReturnable(now) ? "ETYKIETA ZWROTU " : "BRAK ZWROTU ") + item.sku();
    }
}
