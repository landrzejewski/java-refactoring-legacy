package pl.training.exercises.m5.ex03_customer_request.solution;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import pl.training.exercises.m5.ex03_customer_request.RequestDeskOperations;
import pl.training.exercises.m5.ex03_customer_request.RequestForm;

/** Biuro obsługi: jedna kolejka zgłoszeń. Pierwszeństwo zna zgłoszenie ({@code handledFirst()}), nie przeciążenie. */
public class RequestDesk implements RequestDeskOperations {
    private final List<CustomerRequest> queue = new ArrayList<>();

    public void register(CustomerRequest request) {
        queue.add(request);
    }

    @Override
    public void submit(RequestForm form) {
        register(toRequest(form));
    }

    private CustomerRequest toRequest(RequestForm form) {
        if (form.complaint()) {
            return new ComplaintRequest(form.id(), form.submittedOn(), form.warranty());
        }
        return new ReturnRequest(form.id(), form.submittedOn());
    }

    @Override
    public Optional<String> takeNext() {
        if (queue.isEmpty()) {
            return Optional.empty();
        }
        CustomerRequest next = queue.stream().filter(CustomerRequest::handledFirst).findFirst().orElse(queue.getFirst());
        queue.remove(next);
        return Optional.of(next.reference());
    }
}
