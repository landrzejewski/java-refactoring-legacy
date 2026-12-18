package pl.training.workshop.m6.s02_polymorphism.start;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/**
 * Start: członkostwo klienta z rodzajem zapisanym w polu {@code type}. Reguły zależne od rodzaju leżą w trzech
 * serwisach i każdy z nich sprawdza ten sam warunek (slajd 6.2, Repeated Switches). Nowy rodzaj, np.
 * {@code STUDENT}, wymaga odnalezienia i zmiany wszystkich takich miejsc.
 */
public class Membership {
    private final String customerId;
    private final MembershipType type;
    private final int users;

    public Membership(String customerId, MembershipType type, int users) {
        this.customerId = customerId;
        this.type = type;
        this.users = users;
    }

    public String getCustomerId() {
        return customerId;
    }

    public MembershipType getType() {
        return type;
    }

    /** Liczba kont użytkowników. Ma znaczenie tylko dla członkostwa firmowego. */
    public int getUsers() {
        return users;
    }
}
