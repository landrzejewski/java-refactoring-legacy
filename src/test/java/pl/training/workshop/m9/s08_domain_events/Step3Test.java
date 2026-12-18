package pl.training.workshop.m9.s08_domain_events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m9/s08 step3")
final class Step3Test extends DomainEventsContractTest {
    @Override
    protected Shop newShop(Database db, PaymentGateway gateway, Mailer mailer, Clock clock) {
        return new pl.training.workshop.m9.s08_domain_events.step3.ShopApp(db, gateway, mailer, clock);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s08_domain_events.step3";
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

    /** Co najmniej raz bez deduplikacji: ponowne dostarczenie powtarza skutki. To motywacja kroku 4. */
    @Test
    @DisplayName("awaria przekaźnika przed oznaczeniem: ponowne dostarczenie dubluje punkty, wysyłkę i e-mail")
    void redeliveryDuplicatesEffects() {
        relayCrashesAfterDeliveryThenRetries();
        assertEquals(50, shop.points("anna"));
        assertEquals(2, shop.shipmentsScheduled("Z1"));
        assertEquals(List.of(paidMail(), paidMail()), mails());
    }

    /** Ponowienie bez kolejności per agregat: e-mail o wysyłce wyprzedza e-mail o płatności. To motywacja kroku 4. */
    @Test
    @DisplayName("po nieudanym OrderPaid przekaźnik dostarcza OrderShipped tego samego zamówienia za wcześnie")
    void shippedOvertakesPaid() {
        paidEventFailsWhileShippedEventWaits();
        assertEquals(List.of(shippedMail(), paidMail()), mails());
    }
}
