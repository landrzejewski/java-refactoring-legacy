package pl.training.exercises.m5.ex03_customer_request.start;

import java.time.LocalDate;

import pl.training.exercises.m5.ex03_customer_request.ServiceRequest;

/** Reklamacja: z rękojmi (RK) albo z gwarancji producenta (RK-G). */
public class ComplaintRequest implements ServiceRequest {
    private final String id;
    private final LocalDate submittedOn;
    private final boolean warranty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ComplaintRequest(String id, LocalDate submittedOn, boolean warranty) {
        this.id = id;
        this.submittedOn = submittedOn;
        this.warranty = warranty;
    }

    public String id() {
        return id;
    }

    public LocalDate submittedOn() {
        return submittedOn;
    }

    @Override
    public String reference() {
        return String.format("%s/%s", warranty ? "RK-G" : "RK", id);
    }

    @Override
    public boolean isOverdue(LocalDate today) {
        return today.isAfter(submittedOn.plusDays(14));
    }
}
