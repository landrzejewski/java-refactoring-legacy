package pl.training.workshop.m4.s06_extract_class;

/** Wysyłka SMS i e-maili. Kontrakt sceny - nie zmieniaj. */
public interface Messaging {
    void sms(String phone, String text);

    void email(String address, String text);
}
