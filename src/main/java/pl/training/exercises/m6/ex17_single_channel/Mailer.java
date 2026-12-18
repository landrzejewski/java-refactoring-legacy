package pl.training.exercises.m6.ex17_single_channel;

/**
 * Port do serwera poczty. Kontrakt ćwiczenia: nie zmieniaj.
 *
 * <p>Też ma jedną implementację produkcyjną, ale to nie jest wzorzec „na zapas”: to granica z infrastrukturą
 * i szew, przez który test podstawia rejestrującą fałszywkę.
 */
public interface Mailer {
    void send(String to, String subject, String body);
}
