package pl.training.workshop.m7.s01_break_dependencies.step4;

/**
 * Wyodrębniony interfejs (Extract Interface) z jedną metodą o sygnaturze zgodnej z {@code Mailer.send}.
 * Tylko to, czego używa {@code PaymentReminder} - zasada segregacji interfejsów (punkt 3.2).
 */
public interface MailSender {
    void send(String to, String text);
}
