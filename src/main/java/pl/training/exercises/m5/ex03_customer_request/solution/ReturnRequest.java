package pl.training.exercises.m5.ex03_customer_request.solution;

import java.time.LocalDate;

/** Zwrot towaru w ciągu 14 dni od zakupu. */
public class ReturnRequest extends CustomerRequest {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReturnRequest(String id, LocalDate submittedOn) {
        super(id, submittedOn);
    }

    @Override
    public boolean handledFirst() {
        return false;
    }

    @Override
    protected String prefix() {
        return "ZW";
    }
}
