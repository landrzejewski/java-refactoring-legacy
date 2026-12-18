package pl.training.workshop.m5.s00b_dispatch_overloading;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s00b_dispatch_overloading.start.BatchSettlement;

@DisplayName("m5/s00b start")
final class StartTest extends DispatchContractTest {
    @Override
    protected SettlementOperations newSettlement() {
        return new BatchSettlement();
    }
}
