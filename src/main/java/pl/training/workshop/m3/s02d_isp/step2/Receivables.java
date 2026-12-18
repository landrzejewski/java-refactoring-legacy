package pl.training.workshop.m3.s02d_isp.step2;

import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m3.s02d_isp.Invoice;

/** Rola wobec windykacji: nieopłacone faktury z terminem przed podaną datą. Dubler to jednometodowa lambda. */
public interface Receivables {
    List<Invoice> unpaid(LocalDate dueBefore);
}
