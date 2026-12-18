package pl.training.exercises.m7.ex01_low_stock_alert;

/**
 * Bramka SMS jako singleton. Pierwsze {@link #getInstance()} łączy się z operatorem, więc poza produkcją
 * rzuca wyjątek. Kod, który woła {@code SmsGateway.getInstance().send(...)}, nie ma szwu (slajd 7.1). Nie zmieniaj.
 */
public final class SmsGateway {
    private static SmsGateway instance;

    private SmsGateway() {
        throw new IllegalStateException("SMS provider sms.shop.example unreachable");
    }

    public static synchronized SmsGateway getInstance() {
        if (instance == null) {
            instance = new SmsGateway();
        }
        return instance;
    }

    public void send(String phone, String text) {
        // w produkcji: wywołanie API operatora
    }
}
