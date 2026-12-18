package pl.training.workshop.m9.s08_domain_events;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s08 start")
final class StartTest extends DomainEventsContractTest {
    @Override
    protected Shop newShop(Database db, PaymentGateway gateway, Mailer mailer, Clock clock) {
        return new pl.training.workshop.m9.s08_domain_events.start.ShopApp(db, gateway, mailer, clock);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s08_domain_events.start";
    }
}
