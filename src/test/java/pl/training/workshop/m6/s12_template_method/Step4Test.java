package pl.training.workshop.m6.s12_template_method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m6.s12_template_method.step4.CsvSalesReport;
import pl.training.workshop.m6.s12_template_method.step4.HtmlSalesReport;
import pl.training.workshop.m6.s12_template_method.step4.SalesReport;

@DisplayName("m6/s12 step4")
final class Step4Test extends SalesReportContractTest {
    @Override
    protected SalesReportRenderer newCsvReport() {
        return new CsvSalesReport();
    }

    @Override
    protected SalesReportRenderer newHtmlReport() {
        return new HtmlSalesReport();
    }

    /** Struktura po kroku 4: szkielet algorytmu jest w klasie bazowej i nie da się go nadpisać. */
    @Test
    @DisplayName("render jest final w SalesReport, a podklasy go nie deklarują")
    void templateMethodIsFinalInBaseClass() throws NoSuchMethodException {
        Method render = SalesReport.class.getDeclaredMethod("render", List.class);
        assertTrue(Modifier.isFinal(render.getModifiers()));
        for (Class<?> format : List.of(CsvSalesReport.class, HtmlSalesReport.class)) {
            assertEquals(List.of(), Arrays.stream(format.getDeclaredMethods())
                    .map(Method::getName).filter("render"::equals).toList(), format.getSimpleName());
        }
    }
}
