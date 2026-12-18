package pl.training.exercises.m2.ex01_refund_effects;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex01 start")
final class StartTest extends RefundEffectsContractTest {
    @Override
    protected Refunds newRefundService(ReturnBook book, RefundGateway gateway, Ledger ledger, SmsSender sms) {
        return new pl.training.exercises.m2.ex01_refund_effects.start.RefundService(book, gateway, ledger, sms);
    }
}
