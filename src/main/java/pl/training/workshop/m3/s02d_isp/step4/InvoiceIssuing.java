package pl.training.workshop.m3.s02d_isp.step4;

import pl.training.workshop.m3.s02d_isp.Correction;
import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.InvoiceId;
import pl.training.workshop.m3.s02d_isp.Order;

/** Rola wobec obsługi zamówień: wystawianie i korekta. Dwie metody, bo ten klient zawsze używa ich razem. */
public interface InvoiceIssuing {
    Invoice issue(Order order);

    void correct(InvoiceId id, Correction correction);
}
