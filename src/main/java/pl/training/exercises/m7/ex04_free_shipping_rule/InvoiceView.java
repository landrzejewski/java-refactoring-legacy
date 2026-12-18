package pl.training.exercises.m7.ex04_free_shipping_rule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Projekt faktury. Kontrakt ćwiczenia - nie zmieniaj. */
public interface InvoiceView {
    /** Pozycje faktury w postaci tekstowej, w kolejności druku. */
    List<String> lines(BigDecimal goodsValue);

    /** Termin płatności faktury wystawionej w podanym dniu. */
    LocalDate paymentDue(LocalDate issuedOn);
}
