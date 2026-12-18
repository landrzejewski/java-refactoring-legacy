package pl.training.workshop.m2.s08_seams.step2;

/** Statyczna wysyłka przez serwer SMTP. Poza produkcją serwer jest nieosiągalny, a wysłanego maila test nie zobaczy. */
public final class SmtpMailer {
    private SmtpMailer() {
    }

    public static void send(String to, String body) {
        throw new IllegalStateException("SMTP server smtp.shop.example unreachable");
    }
}
