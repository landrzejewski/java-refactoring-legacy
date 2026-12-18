package pl.training.exercises.m5.ex03_customer_request.start;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import pl.training.exercises.m5.ex03_customer_request.ServiceRequest;

/** Zwrot towaru w ciągu 14 dni od zakupu. */
public class ReturnRequest implements ServiceRequest {
    private final String id;
    private final LocalDate submittedOn;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReturnRequest(String id, LocalDate submittedOn) {
        this.id = id;
        this.submittedOn = submittedOn;
    }

    public String id() {
        return id;
    }

    public LocalDate submittedOn() {
        return submittedOn;
    }

    @Override
    public String reference() {
        return "ZW/" + id;
    }

    @Override
    public boolean isOverdue(LocalDate today) {
        return ChronoUnit.DAYS.between(submittedOn, today) > 14;
    }
}
