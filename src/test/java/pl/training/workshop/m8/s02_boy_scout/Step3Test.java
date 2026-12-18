package pl.training.workshop.m8.s02_boy_scout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Krok 3 to właściwe zadanie, czyli zmiana zachowania. Ma własny test, którego nie ma w kontrakcie porządków.
 */
@DisplayName("m8/s02 step3")
final class Step3Test extends PackingListContractTest {
    @Override
    protected PackingLists printer() {
        return new pl.training.workshop.m8.s02_boy_scout.step3.PackingListPrinter();
    }

    @Test
    @DisplayName("zamówienie z pakowaniem na prezent ma na końcu linię „Pakowanie na prezent: TAK”, reszta bez zmian")
    void giftWrapAddsLineAtTheEnd() {
        PackingOrder gift = new PackingOrder(ORDER.orderId(), ORDER.customerName(), ORDER.items(), true);
        assertEquals(printer().print(ORDER) + "Pakowanie na prezent: TAK\n", printer().print(gift));
    }
}
