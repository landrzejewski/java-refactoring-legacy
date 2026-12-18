package pl.training.exercises.m9.ex09_notifications_module.solution.customers;

/** Model opublikowany modułu klientów: dane kontaktowe w chwili zapytania. */
public record Contact(String customerId, String email, String phone) {
    public boolean hasPhone() {
        return phone != null && !phone.isBlank();
    }
}
