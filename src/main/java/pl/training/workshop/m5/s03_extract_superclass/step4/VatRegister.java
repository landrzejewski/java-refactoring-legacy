package pl.training.workshop.m5.s03_extract_superclass.step4;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s03_extract_superclass.DocumentRow;
import pl.training.workshop.m5.s03_extract_superclass.VatRegisterOperations;

/**
 * Krok 4: klient na typie bazowym. Jedna lista {@code List<Document>}, jedno {@code add(Document)} i jedna pętla.
 * Znak kwoty zna dokument ({@code signedNet()}), a nie przeciążenie wybrane przez kompilator.
 *
 * <p>Przeciążenia {@code add(Invoice)} i {@code add(CreditNote)} zniknęły w tym samym kroku. Gdyby zostały obok
 * {@code add(Document)}, wywołanie ze zmienną typu {@code Document} (jak w {@link #record}) zawsze wybierałoby
 * {@code add(Document)}, bez względu na klasę obiektu.
 */
public class VatRegister implements VatRegisterOperations {
    private final List<Document> documents = new ArrayList<>();

    public void add(Document document) {
        documents.add(document);
    }

    @Override
    public void record(DocumentRow row) {
        add(toDocument(row));
    }

    private Document toDocument(DocumentRow row) {
        if (row.correction()) {
            return new CreditNote(row.number(), row.issueDate(), row.net());
        }
        return new Invoice(row.number(), row.issueDate(), row.net());
    }

    @Override
    public BigDecimal monthlyNet(YearMonth month) {
        BigDecimal total = BigDecimal.ZERO;
        for (Document document : documents) {
            if (document.isIssuedIn(month)) {
                total = total.add(document.signedNet());
            }
        }
        return total;
    }
}
