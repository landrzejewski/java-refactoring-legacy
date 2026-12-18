package pl.training.exercises.m5.ex03_customer_request.solution;

import java.time.LocalDate;

/** Reklamacja: z rękojmi (RK) albo z gwarancji producenta (RK-G). */
public class ComplaintRequest extends CustomerRequest {
    private final boolean warranty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ComplaintRequest(String id, LocalDate submittedOn, boolean warranty) {
        super(id, submittedOn);
        this.warranty = warranty;
    }

    @Override
    public boolean handledFirst() {
        return true; // reklamacje mają ustawowy termin
    }

    @Override
    protected String prefix() {
        return warranty ? "RK-G" : "RK";
    }
}
