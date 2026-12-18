package pl.training.workshop.m4.s07_encapsulate_field;

import java.math.BigDecimal;
import java.util.Date;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s07_encapsulate_field.step3.CheckoutService;
import pl.training.workshop.m4.s07_encapsulate_field.step3.GiftCard;
import pl.training.workshop.m4.s07_encapsulate_field.step3.RefundService;

@DisplayName("m4/s07 step3")
final class Step3Test extends GiftCardContractTest<GiftCard> {
    @Override
    protected GiftCard newCard(String code, BigDecimal balance, Date expiresAt) {
        return new GiftCard(code, balance, expiresAt);
    }

    @Override
    protected BigDecimal pay(GiftCard card, BigDecimal amount, Date now) {
        return new CheckoutService().payWithGiftCard(card, amount, now);
    }

    @Override
    protected BigDecimal refund(GiftCard card, BigDecimal amount) {
        return new RefundService().refundToGiftCard(card, amount);
    }
}
