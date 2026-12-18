package pl.training.workshop.m7.s11_boolean_parameter;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m7.s11_boolean_parameter.step2.AccountingFeed;
import pl.training.workshop.m7.s11_boolean_parameter.step2.AdminDownload;
import pl.training.workshop.m7.s11_boolean_parameter.step2.DailySalesArchive;
import pl.training.workshop.m7.s11_boolean_parameter.step2.NewsletterService;
import pl.training.workshop.m7.s11_boolean_parameter.step2.SalesReportExporter;

@DisplayName("m7/s11 step2")
final class Step2Test extends BooleanParameterContractTest {
    @Override
    protected Map<String, Function<List<SalesRow>, byte[]>> clients() {
        var exporter = new SalesReportExporter();
        return Map.of("archive", new DailySalesArchive(exporter)::archive,
                "admin", new AdminDownload(exporter)::download,
                "accounting", new AccountingFeed(exporter)::feed);
    }

    @Override
    protected void subscribe(SubscriberStore store, String email, boolean marketingConsent) {
        new NewsletterService(store).subscribe(email, marketingConsent);
    }

    @Override
    protected Class<?> exporterType() {
        return SalesReportExporter.class;
    }

    @Override
    protected Class<?> newsletterType() {
        return NewsletterService.class;
    }

    @Override
    protected FlagMethod flagMethod() {
        return FlagMethod.DEPRECATED;
    }
}
