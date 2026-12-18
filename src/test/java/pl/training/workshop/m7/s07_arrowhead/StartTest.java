package pl.training.workshop.m7.s07_arrowhead;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s07 start")
final class StartTest extends RefundContractTest {
    @Override
    protected Refunds service(List<RefundResult> auditLog) {
        return new pl.training.workshop.m7.s07_arrowhead.start.RefundService(auditLog)::refund;
    }
}
