package pl.training.workshop.m3.s02d_isp;

import java.time.Clock;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m3.s02d_isp.step2.DebtCollection;
import pl.training.workshop.m3.s02d_isp.step2.ShopBilling;

@DisplayName("m3/s02d step2")
final class Step2Test extends BillingContractTest {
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
        return "pl.training.workshop.m3.s02d_isp.step2";
    }

    @Override
    protected Set<String> clientsOnFatInterface() {
        return Set.of("OrderFulfilment", "MonthlyReport");
    }
}
