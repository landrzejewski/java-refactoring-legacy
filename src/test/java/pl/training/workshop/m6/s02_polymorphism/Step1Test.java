package pl.training.workshop.m6.s02_polymorphism;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s02 step1")
final class Step1Test extends MembershipContractTest {
    @Override
    protected MembershipCatalog newCatalog() {
        return new pl.training.workshop.m6.s02_polymorphism.step1.MembershipModule();
    }
}
