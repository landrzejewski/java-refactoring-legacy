package pl.training.workshop.m3.s02d_isp.start;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import pl.training.workshop.m3.s02d_isp.Correction;
import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.InvoiceId;
import pl.training.workshop.m3.s02d_isp.Order;

/**
 * Jeden interfejs dla wszystkich klientów (slajd 3.2 „ISP: interfejsy ról”). Każdy klient zależy od czterech
 * metod, a używa jednej albo dwóch.
 */
public interface InvoiceService {
    Invoice issue(Order order);

    void correct(InvoiceId id, Correction correction);

    List<Invoice> unpaid(LocalDate dueBefore);

    BigDecimal monthlyRevenue(YearMonth month);
}
