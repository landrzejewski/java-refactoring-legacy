package pl.training.workshop.m3.s04_clean_architecture;

/** Symulowany klient SMTP (krąg zewnętrzny). Testy go podstawiają. Nie zmieniaj. */
public interface Smtp {
    void send(String to, String body);
}
