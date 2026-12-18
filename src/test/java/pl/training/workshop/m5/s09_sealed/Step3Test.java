package pl.training.workshop.m5.s09_sealed;

import java.math.BigDecimal;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s09_sealed.step3.Blik;
import pl.training.workshop.m5.s09_sealed.step3.Card;
import pl.training.workshop.m5.s09_sealed.step3.FeeCalculator;
import pl.training.workshop.m5.s09_sealed.step3.PaymentLabel;
import pl.training.workshop.m5.s09_sealed.step3.PaymentMethod;
import pl.training.workshop.m5.s09_sealed.step3.SettlementSchedule;
import pl.training.workshop.m5.s09_sealed.step3.Transfer;

@DisplayName("m5/s09 step3")
final class Step3Test extends PaymentMethodContractTest<PaymentMethod> {
    @Override
    protected Class<PaymentMethod> paymentMethodType() {
        return PaymentMethod.class;
    }

    @Override
    protected PaymentMethod card(String number) {
        return new Card(number);
    }

    @Override
    protected PaymentMethod transfer(String iban) {
        return new Transfer(iban);
    }

    @Override
    protected PaymentMethod blik(String phone) {
        return new Blik(phone);
    }

    @Override
    protected BigDecimal fee(PaymentMethod method, BigDecimal amount) {
        return new FeeCalculator().fee(method, amount);
    }

    @Override
    protected String label(PaymentMethod method) {
        return new PaymentLabel().label(method);
    }

    @Override
    protected int settlementDays(PaymentMethod method) {
        return new SettlementSchedule().days(method);
    }

    @Override
    protected Set<String> classesWithExhaustiveSwitch() {
        return Set.of("FeeCalculator", "PaymentLabel");
    }
}
