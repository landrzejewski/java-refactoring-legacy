package pl.training.workshop.m1.s02_feedback_loop.step3;

/** Prawdziwy serwer pocztowy. Poza produkcją niedostępny. */
final class SmtpMailer {

    private SmtpMailer() {
    }

    static void send(String to, String text) {
        throw new IllegalStateException("SmtpMailer: serwer smtp.shop.example niedostępny poza produkcją");
    }
}
