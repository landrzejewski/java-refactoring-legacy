package pl.training.workshop.m3.s04_clean_architecture.step4.adapter;

import java.math.BigDecimal;

import pl.training.workshop.m3.s04_clean_architecture.Smtp;
import pl.training.workshop.m3.s04_clean_architecture.step4.core.CustomerNotifier;

/** Adapter wyjściowy: port {@link CustomerNotifier} przez SMTP. */
public class SmtpCustomerNotifier implements CustomerNotifier {
    private final Smtp smtp;

    public SmtpCustomerNotifier(Smtp smtp) {
        this.smtp = smtp;
    }

    @Override
    public void orderPlaced(String email, long orderId, BigDecimal total) {
        smtp.send(email, "Zamówienie " + orderId + " na kwotę " + total);
    }
}
