package pl.training.workshop.m2.s08_seams.step3;

/**
 * Delegat instancyjny dla statycznego {@code SmtpMailer.send} (Introduce Instance Delegator). Sygnatura
 * zgodna z metodą statyczną, więc implementacją produkcyjną jest referencja {@code SmtpMailer::send}.
 */
@FunctionalInterface
public interface ReportSender {
    void send(String to, String report);
}
