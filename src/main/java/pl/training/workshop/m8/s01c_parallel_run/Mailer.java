package pl.training.workshop.m8.s01c_parallel_run;

/** Wysyłka e-maili do klientów. */
public interface Mailer {
    void send(String to, String subject, String body);
}
