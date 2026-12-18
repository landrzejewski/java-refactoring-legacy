package pl.training.workshop.m3.s02d_isp;

import java.time.Clock;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m3.s02d_isp.step3.DebtCollection;
import pl.training.workshop.m3.s02d_isp.step3.ShopBilling;

@DisplayName("m3/s02d step3")
final class Step3Test extends BillingContractTest {
    @Override
    protected BillingDesk billing(Clock clock) {
        return new ShopBilling(clock);
    }

    /** Interfejs roli Receivables: dubler to jednometodowa lambda. */
    @Override
    protected Reminders debtCollectionOver(List<Invoice> unpaid) {
        return new DebtCollection(dueBefore -> unpaid);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s02d_isp.step3";
    }

    @Override
    protected Set<String> clientsOnFatInterface() {
        return Set.of("OrderFulfilment");
    }
}
