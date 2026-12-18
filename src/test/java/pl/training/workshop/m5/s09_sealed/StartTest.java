package pl.training.workshop.m5.s09_sealed;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s09_sealed.start.Blik;
import pl.training.workshop.m5.s09_sealed.start.Card;
import pl.training.workshop.m5.s09_sealed.start.FeeCalculator;
import pl.training.workshop.m5.s09_sealed.start.PaymentLabel;
import pl.training.workshop.m5.s09_sealed.start.PaymentMethod;
import pl.training.workshop.m5.s09_sealed.start.SettlementSchedule;
import pl.training.workshop.m5.s09_sealed.start.Transfer;

@DisplayName("m5/s09 start")
final class StartTest extends PaymentMethodContractTest<PaymentMethod> {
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
}
