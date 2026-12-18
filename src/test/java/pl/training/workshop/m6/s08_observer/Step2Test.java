package pl.training.workshop.m6.s08_observer;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s08 step2")
final class Step2Test extends OrderCompletionContractTest {
    @Override
    protected OrderCompletion newCompletion(OrderRepository repository, Mailer mailer, Warehouse warehouse,
                                            LoyaltyProgram loyalty) {
        return new pl.training.workshop.m6.s08_observer.step2.ShopAssembly(repository, mailer, warehouse, loyalty)
                .orderCompletion();
    }
}
