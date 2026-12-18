package pl.training.exercises.m5.ex02_company_tax_id.solution;

/** Osoba prywatna. Nie dziedziczy już NIP, więc nie musi go odrzucać. */
public class IndividualCustomer extends Customer {
    public IndividualCustomer(String name, String email) {
        super(name, email);
    }
}
