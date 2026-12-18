package pl.training.workshop.m6.s08_observer;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s08 start")
final class StartTest extends OrderCompletionContractTest {
    @Override
    protected OrderCompletion newCompletion(OrderRepository repository, Mailer mailer, Warehouse warehouse,
                                            LoyaltyProgram loyalty) {
        return new pl.training.workshop.m6.s08_observer.start.ShopAssembly(repository, mailer, warehouse, loyalty)
                .orderCompletion();
    }
}
