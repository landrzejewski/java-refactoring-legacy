package pl.training.workshop.m6.s02_polymorphism.step1;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/** Członkostwo Plus. */
record Plus(String customerId) implements Membership {
    @Override
    public MembershipType type() {
        return MembershipType.PLUS;
    }
}
