package pl.training.workshop.m6.s02_polymorphism;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s02 step2")
final class Step2Test extends MembershipContractTest {
    @Override
    protected MembershipCatalog newCatalog() {
        return new pl.training.workshop.m6.s02_polymorphism.step2.MembershipModule();
    }
}
