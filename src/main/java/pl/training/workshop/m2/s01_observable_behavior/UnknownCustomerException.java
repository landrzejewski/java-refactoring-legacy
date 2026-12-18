package pl.training.workshop.m2.s01_observable_behavior;

/**
 * Zamówienie wskazuje klienta, którego nie ma w bazie. Typ i treść komunikatu czytają klienci serwisu
 * (panel obsługi, monitoring), więc należą do zachowania obserwowalnego (slajd 2.1). Nie zmieniaj.
 */
public class UnknownCustomerException extends RuntimeException {
    public UnknownCustomerException(String message) {
        super(message);
    }
}
