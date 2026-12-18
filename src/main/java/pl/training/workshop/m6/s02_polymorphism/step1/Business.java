package pl.training.workshop.m6.s02_polymorphism.step1;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/** Członkostwo firmowe: jedyny rodzaj, dla którego liczba użytkowników ma znaczenie. */
record Business(String customerId, int users) implements Membership {
    @Override
    public MembershipType type() {
        return MembershipType.BUSINESS;
    }
}
