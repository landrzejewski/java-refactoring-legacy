package pl.training.workshop.m7.s11_boolean_parameter;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m7.s11_boolean_parameter.step3.AccountingFeed;
import pl.training.workshop.m7.s11_boolean_parameter.step3.AdminDownload;
import pl.training.workshop.m7.s11_boolean_parameter.step3.DailySalesArchive;
import pl.training.workshop.m7.s11_boolean_parameter.step3.Header;
import pl.training.workshop.m7.s11_boolean_parameter.step3.NewsletterService;
import pl.training.workshop.m7.s11_boolean_parameter.step3.SalesReportExporter;

@DisplayName("m7/s11 step3")
final class Step3Test extends BooleanParameterContractTest {
    @Override
    protected byte[] exportWithFlags(List<SalesRow> rows, boolean compressed, boolean includeHeader) {
        // tabela tłumaczenia dawnych flag na nowe API
        var exporter = new SalesReportExporter();
        var header = includeHeader ? Header.INCLUDED : Header.EXCLUDED;
        return compressed ? exporter.exportCompressed(rows, header) : exporter.exportPlain(rows, header);
    }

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
        return FlagMethod.REMOVED;
    }
}
