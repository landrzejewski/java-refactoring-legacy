package pl.training.workshop.m3.s02d_isp;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m3.s02d_isp.step1.DebtCollection;
import pl.training.workshop.m3.s02d_isp.step1.InvoiceService;
import pl.training.workshop.m3.s02d_isp.step1.ShopBilling;

@DisplayName("m3/s02d step1")
final class Step1Test extends BillingContractTest {
    @Override
    protected BillingDesk billing(Clock clock) {
        return new ShopBilling(clock);
    }

    /** Gruby interfejs: dubler implementuje cztery metody, choć windykacja używa jednej. */
    @Override
    protected Reminders debtCollectionOver(List<Invoice> unpaid) {
        return new DebtCollection(new InvoiceService() {
            @Override
            public Invoice issue(Order order) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void correct(InvoiceId id, Correction correction) {
                throw new UnsupportedOperationException();
            }

            @Override
            public List<Invoice> unpaid(LocalDate dueBefore) {
                return unpaid;
            }

            @Override
            public BigDecimal monthlyRevenue(YearMonth month) {
                throw new UnsupportedOperationException();
            }
        });
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s02d_isp.step1";
    }

    @Override
    protected Set<String> clientsOnFatInterface() {
        return Set.of("OrderFulfilment", "DebtCollection", "MonthlyReport");
    }
}
