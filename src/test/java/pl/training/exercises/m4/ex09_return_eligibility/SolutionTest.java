package pl.training.exercises.m4.ex09_return_eligibility;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m4.ex09_return_eligibility.solution.ReturnDesk;
import pl.training.exercises.m4.ex09_return_eligibility.solution.ReturnItem;
import pl.training.exercises.m4.ex09_return_eligibility.solution.ReturnLabelService;

@DisplayName("m4/ex09 solution")
final class SolutionTest extends ReturnEligibilityContractTest<ReturnItem> {
    @Override
    protected ReturnItem newItem(String sku, LocalDateTime deliveredAt, boolean hygieneOpened) {
        return new ReturnItem(sku, deliveredAt, hygieneOpened);
    }

    @Override
    protected boolean canReturn(ReturnItem item, LocalDateTime now) {
        return new ReturnDesk().canReturn(item, now);
    }

    @Override
    protected String label(ReturnItem item, LocalDateTime now) {
        return new ReturnLabelService().label(item, now);
    }
}
