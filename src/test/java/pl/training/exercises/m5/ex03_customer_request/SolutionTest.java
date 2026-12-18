package pl.training.exercises.m5.ex03_customer_request;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex03_customer_request.solution.ComplaintRequest;
import pl.training.exercises.m5.ex03_customer_request.solution.RequestDesk;
import pl.training.exercises.m5.ex03_customer_request.solution.ReturnRequest;

@DisplayName("m5/ex03 solution")
final class SolutionTest extends CustomerRequestContractTest {
    @Override
    protected ServiceRequest newReturn(String id, LocalDate submittedOn) {
        return new ReturnRequest(id, submittedOn);
    }

    @Override
    protected ServiceRequest newComplaint(String id, LocalDate submittedOn, boolean warranty) {
        return new ComplaintRequest(id, submittedOn, warranty);
    }

    @Override
    protected RequestDeskOperations newDesk() {
        return new RequestDesk();
    }
}
