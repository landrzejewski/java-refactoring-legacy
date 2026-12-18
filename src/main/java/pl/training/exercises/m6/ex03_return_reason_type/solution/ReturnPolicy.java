package pl.training.exercises.m6.ex03_return_reason_type.solution;

/** Regulamin zwrotów: sklep płaci za odesłanie, gdy to jego wina. */
public class ReturnPolicy {
    public boolean shopPaysShipping(ReturnItem item) {
        return item.reason().shopPaysShipping();
    }
}
