package pl.training.workshop.m5.s00b_dispatch_overloading;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s00b_dispatch_overloading.step3.BatchSettlement;

@DisplayName("m5/s00b step3")
final class Step3Test extends DispatchContractTest {
    @Override
    protected SettlementOperations newSettlement() {
        return new BatchSettlement();
    }

    @Override
    protected boolean fixesBlikFeeDescription() {
        return true;
    }
}
