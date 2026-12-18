package pl.training.workshop.m5.s03_extract_superclass.step4;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Nota korygująca: zmniejsza sprzedaż miesiąca o swoją kwotę netto. */
public class CreditNote extends Document {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CreditNote(String number, LocalDate issueDate, BigDecimal net) {
        super(number, issueDate, net);
    }

    @Override
    public BigDecimal signedNet() {
        return net().negate();
    }

    @Override
    protected String prefix() {
        return "KOR/";
    }
}
