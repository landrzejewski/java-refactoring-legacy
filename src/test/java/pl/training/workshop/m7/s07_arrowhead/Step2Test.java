package pl.training.workshop.m7.s07_arrowhead;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s07 step2")
final class Step2Test extends RefundContractTest {
    @Override
    protected Refunds service(List<RefundResult> auditLog) {
        return new pl.training.workshop.m7.s07_arrowhead.step2.RefundService(auditLog)::refund;
    }
}
