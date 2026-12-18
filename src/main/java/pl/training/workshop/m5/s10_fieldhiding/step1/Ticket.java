package pl.training.workshop.m5.s10_fieldhiding.step1;

/**
 * Krok 1 sceny s10: jedno pole zamiast dwóch slotów (Encapsulate Field i parametr konstruktora).
 *
 * Co się zmieniło: {@code type} jest prywatne i {@code final}, a wartość ustawia konstruktor
 * {@code protected Ticket(String type)}. Publiczny konstruktor bez parametrów przekazuje {@code "NORMAL"},
 * więc {@code new Ticket()} działa jak dotąd. Do odczytu służy {@code type()}.
 *
 * Koszt: publiczne pole zniknęło z API. Co zostaje: statyczne {@code category()}, więc etykieta
 * studenta to na razie {@code "BILET: STUDENT"}.
 */
public class Ticket {
    private final String type;

    public Ticket() {
        this("NORMAL");
    }

    // dodane w kroku 1: podklasa przekazuje swoją wartość, zamiast deklarować drugie pole
    protected Ticket(String type) {
        this.type = type;
    }

    public String type() {
        return type;
    }

    public static String category() {
        return "BILET";
    }

    public String label() {
        return category() + ": " + type;
    }
}
