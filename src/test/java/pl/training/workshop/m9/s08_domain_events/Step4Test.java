package pl.training.workshop.m9.s08_domain_events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m9/s08 step4")
final class Step4Test extends DomainEventsContractTest {
    @Override
    protected Shop newShop(Database db, PaymentGateway gateway, Mailer mailer, Clock clock) {
        return new pl.training.workshop.m9.s08_domain_events.step4.ShopApp(db, gateway, mailer, clock);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s08_domain_events.step4";
    }

    @Override
    protected boolean publishesEvents() {
        return true;
    }

    @Override
    protected boolean usesOutbox() {
        return true;
    }

    @Override
    protected boolean deliversAsynchronously() {
        return true;
    }

    /**
     * Łapie odbiorcę bez skrzynki odbiorczej. Zapisu do skrzynki w osobnej transakcji, zatwierdzonej przed zmianą,
     * ten scenariusz nie wykryje (pierwsze dostarczenie się udało) - łapią go loyaltyFailureAndPayment
     * i eventsOfOneOrderKeepTheirOrder.
     */
    @Test
    @DisplayName("awaria przekaźnika przed oznaczeniem: ponowne dostarczenie, a punkty, wysyłka i e-mail - raz")
    void redeliveryIsIdempotent() {
        relayCrashesAfterDeliveryThenRetries();
        assertEquals(25, shop.points("anna"));
        assertEquals(1, shop.shipmentsScheduled("Z1"));
        assertEquals(List.of(paidMail()), mails());
    }

    /** Łapie przekaźnik, który po nieudanym zdarzeniu idzie dalej z kolejnymi zdarzeniami tego samego zamówienia. */
    @Test
    @DisplayName("OrderShipped czeka na OrderPaid tego samego zamówienia")
    void eventsOfOneOrderKeepTheirOrder() {
        paidEventFailsWhileShippedEventWaits();
        assertEquals(List.of(paidMail(), shippedMail()), mails());
        assertEquals(25, shop.points("anna"));
    }
}
