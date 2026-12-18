package pl.training.exercises.m4.ex09_return_eligibility.solution;

import java.time.LocalDateTime;

/** Rozwiązanie: formularz pyta pozycję o regułę. */
public class ReturnDesk {

    public ReturnDesk() {
    }

    public boolean canReturn(ReturnItem item, LocalDateTime now) {
        return item.isReturnable(now);
    }
}
