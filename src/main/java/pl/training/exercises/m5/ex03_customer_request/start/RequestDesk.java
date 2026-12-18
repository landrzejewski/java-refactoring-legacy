package pl.training.exercises.m5.ex03_customer_request.start;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

import pl.training.exercises.m5.ex03_customer_request.RequestDeskOperations;
import pl.training.exercises.m5.ex03_customer_request.RequestForm;

/** Biuro obsługi: osobna kolejka i osobne przeciążenie {@code register} dla każdego rodzaju zgłoszenia. */
public class RequestDesk implements RequestDeskOperations {
    private final Deque<ReturnRequest> returns = new ArrayDeque<>();
    private final Deque<ComplaintRequest> complaints = new ArrayDeque<>();

    public void register(ReturnRequest request) {
        returns.addLast(request);
    }

    public void register(ComplaintRequest request) {
        complaints.addLast(request); // reklamacje mają ustawowy termin - obsługujemy je najpierw
    }

    @Override
    public void submit(RequestForm form) {
        if (form.complaint()) {
            register(new ComplaintRequest(form.id(), form.submittedOn(), form.warranty()));
        } else {
            register(new ReturnRequest(form.id(), form.submittedOn()));
        }
    }

    @Override
    public Optional<String> takeNext() {
        if (!complaints.isEmpty()) {
            return Optional.of(complaints.removeFirst().reference());
        }
        if (!returns.isEmpty()) {
            return Optional.of(returns.removeFirst().reference());
        }
        return Optional.empty();
    }
}
