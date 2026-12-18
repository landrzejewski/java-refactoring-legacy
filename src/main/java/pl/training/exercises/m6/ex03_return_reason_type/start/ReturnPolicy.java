package pl.training.exercises.m6.ex03_return_reason_type.start;

/** Regulamin zwrotów: sklep płaci za odesłanie, gdy to jego wina. */
public class ReturnPolicy {
    public boolean shopPaysShipping(ReturnItem item) {
        return item.getReason().equals(ReturnItem.DAMAGED) || item.getReason().equals(ReturnItem.WRONG_ITEM);
    }
}
