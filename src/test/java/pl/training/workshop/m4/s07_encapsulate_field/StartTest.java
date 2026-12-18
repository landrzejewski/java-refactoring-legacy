package pl.training.workshop.m4.s07_encapsulate_field;

import java.math.BigDecimal;
import java.util.Date;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s07_encapsulate_field.start.CheckoutService;
import pl.training.workshop.m4.s07_encapsulate_field.start.GiftCard;
import pl.training.workshop.m4.s07_encapsulate_field.start.RefundService;

@DisplayName("m4/s07 start")
final class StartTest extends GiftCardContractTest<GiftCard> {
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
