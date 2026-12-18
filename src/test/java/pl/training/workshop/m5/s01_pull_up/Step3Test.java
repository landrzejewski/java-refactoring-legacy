package pl.training.workshop.m5.s01_pull_up;

import java.math.BigDecimal;
import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s01_pull_up.step3.BlikPayment;
import pl.training.workshop.m5.s01_pull_up.step3.CardPayment;
import pl.training.workshop.m5.s01_pull_up.step3.TransferPayment;

@DisplayName("m5/s01 step3")
final class Step3Test extends PullUpContractTest {
    @Override
    protected PaymentView card(String reference, BigDecimal amount, Clock clock) {
        return new CardPayment(reference, amount, clock);
    }

    @Override
    protected PaymentView transfer(String reference, BigDecimal amount, Clock clock) {
        return new TransferPayment(reference, amount, clock);
    }

    @Override
    protected PaymentView blik(BigDecimal amount, Clock clock) {
        return new BlikPayment(amount, clock);
    }

    @Override
    protected void resetSequences() {
        CardPayment.resetSequence();
        TransferPayment.resetSequence();
        BlikPayment.resetSequence();
    }
}
