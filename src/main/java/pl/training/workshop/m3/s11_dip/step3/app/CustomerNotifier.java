package pl.training.workshop.m3.s11_dip.step3.app;

/**
 * Krok 3: port wyjściowy. Należy do polityki (leży w {@code app}) i nazywa JEJ potrzebę ("powiadom
 * klienta"), a nie możliwości technologii: nie ma tu MIME, hosta ani kodów SMTP.
 * <p>Niepowodzenie zgłasza {@link IllegalStateException}, bez szczegółów protokołu w kontrakcie. Gdyby
 * port rzucał wyjątek biblioteki pocztowej, technologia wróciłaby do polityki tylnymi drzwiami.
 */
public interface CustomerNotifier {
    void notifyCustomer(String email, String message);
}
