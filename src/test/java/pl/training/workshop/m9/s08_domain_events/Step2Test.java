package pl.training.workshop.m9.s08_domain_events;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s08 step2")
final class Step2Test extends DomainEventsContractTest {
    @Override
    protected Shop newShop(Database db, PaymentGateway gateway, Mailer mailer, Clock clock) {
        return new pl.training.workshop.m9.s08_domain_events.step2.ShopApp(db, gateway, mailer, clock);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s08_domain_events.step2";
    }

    @Override
    protected boolean publishesEvents() {
        return true;
    }

    @Override
    protected boolean usesOutbox() {
        return true;
    }
}
