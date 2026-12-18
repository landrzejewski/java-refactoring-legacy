package pl.training.exercises.m4.ex01_shipping_label;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/ex01 start")
final class StartTest extends LabelPrintingContractTest {
    @Override
    protected LabelPrinting newPrinter(LabelDevice device) {
        return new pl.training.exercises.m4.ex01_shipping_label.start.ShippingLabelPrinter(device);
    }
}
