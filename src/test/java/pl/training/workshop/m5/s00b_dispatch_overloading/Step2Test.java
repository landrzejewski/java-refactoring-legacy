package pl.training.workshop.m5.s00b_dispatch_overloading;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s00b_dispatch_overloading.step2.BatchSettlement;

@DisplayName("m5/s00b step2")
final class Step2Test extends DispatchContractTest {
    @Override
    protected SettlementOperations newSettlement() {
        return new BatchSettlement();
    }

    @Override
    protected boolean fixesBlikFeeDescription() {
        return true;
    }
}
