package pl.training.workshop.m1.s03_debt_register;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m1/s03 step4")
final class Step4Test extends LoyaltyCopiesContractTest {
    @Override
    protected CartSummaryView cart() {
        return new pl.training.workshop.m1.s03_debt_register.step4.CartSummary();
    }

    @Override
    protected CheckoutCalculation checkout() {
        return new pl.training.workshop.m1.s03_debt_register.step4.CheckoutService();
    }

    @Override
    protected InvoiceLines invoice() {
        return new pl.training.workshop.m1.s03_debt_register.step4.InvoiceIssuer();
    }

    /**
     * Dług spłacony: porównanie liczby zamówień z progiem występuje tylko w {@code LoyaltyDiscount}.
     * Łapie spłatę „prawie do końca”, po której jedna kopia zostaje w kodzie.
     */
    @Test
    @DisplayName("reguła stałego klienta ma jedno miejsce: LoyaltyDiscount")
    void ruleLivesInOnePlace() {
        Pattern ruleCopy = Pattern.compile("paidOrders\\s*[<>]|\\d+\\s*-\\s*paidOrders");
        List<String> filesWithRule = Sources.javaFiles("pl.training.workshop.m1.s03_debt_register.step4").stream()
                .filter(file -> ruleCopy.matcher(Sources.read(file)).find())
                .map(Path::getFileName).map(Path::toString).toList();
        assertEquals(List.of("LoyaltyDiscount.java"), filesWithRule);
    }
}
