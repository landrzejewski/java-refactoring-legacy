package pl.training.workshop.m2.s03_test_points;

/** Kontrakt sceny: publiczny punkt wejścia każdego wariantu. Nie zmieniaj. */
public interface OrderConfirmations {
    Confirmation confirm(CustomerOrder order);
}
