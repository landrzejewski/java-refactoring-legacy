package pl.training.workshop.m4.s10_encapsulatefield.step1;

/**
 * Krok 1: Encapsulate Field (Refactor, Encapsulate Fields): pole prywatne i trywialne akcesory
 * getStatus i setStatus na TYM SAMYM polu.
 *
 * <p>Co się zmieniło: klienci nie dotykają już pola, tylko metod. Bez zmian: zachowanie, bo setter
 * przyjmuje wszystko, tak jak wcześniej publiczne pole. To jeszcze nie jest ochrona reguł,
 * ale od teraz każdy zapis przechodzi przez jedną metodę, którą kontrolujemy.
 *
 * <p>Co dalej: setter mówi "ustaw dowolny status", a kasa potrzebuje "zapłać", "wejdź", "anuluj" (krok 2).
 */
public final class Reservation {
    private String status = "NEW";

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
