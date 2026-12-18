package pl.training.exercises.m8.ex01a_tax_engine;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex01a start")
final class StartTest extends TaxEngineContractTest {
    @Override
    protected Invoicing invoicing(Properties config) {
        return new pl.training.exercises.m8.ex01a_tax_engine.start.InvoiceService(config);
    }
}
