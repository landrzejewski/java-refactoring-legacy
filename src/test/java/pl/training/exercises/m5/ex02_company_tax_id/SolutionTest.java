package pl.training.exercises.m5.ex02_company_tax_id;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex02_company_tax_id.solution.CustomerDesk;

@DisplayName("m5/ex02 solution")
final class SolutionTest extends CustomerDeskContractTest {
    @Override
    protected DeskOperations newDesk() {
        return new CustomerDesk();
    }
}
