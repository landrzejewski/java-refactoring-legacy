package pl.training.workshop.m7.s07_arrowhead;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s07 step1")
final class Step1Test extends RefundContractTest {
    @Override
    protected Refunds service(List<RefundResult> auditLog) {
        return new pl.training.workshop.m7.s07_arrowhead.step1.RefundService(auditLog)::refund;
    }
}
