package pl.training.workshop.m5.s05_extract_interface;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s05_extract_interface.start.DeliveryCharge;
import pl.training.workshop.m5.s05_extract_interface.start.Invoice;
import pl.training.workshop.m5.s05_extract_interface.start.Product;

@DisplayName("m5/s05 start")
@SuppressWarnings("deprecation")
final class StartTest extends InvoiceItemsContractTest {
    @Override
    protected InvoiceOperations newInvoice(String number) {
        return new Invoice(number);
    }

    @Override
    protected void addProduct(InvoiceOperations invoice, String sku, String name, BigDecimal net, VatRate rate) {
        ((Invoice) invoice).addItem(new Product(sku, name, net, rate));
    }

    @Override
    protected void addDelivery(InvoiceOperations invoice, String carrier, BigDecimal net) {
        ((Invoice) invoice).addItem(new DeliveryCharge(carrier, net));
    }

    @Override
    protected Class<?> invoiceType() {
        return Invoice.class;
    }

    @Override
    protected Class<?> productType() {
        return Product.class;
    }

    @Override
    protected Class<?> deliveryChargeType() {
        return DeliveryCharge.class;
    }
}
