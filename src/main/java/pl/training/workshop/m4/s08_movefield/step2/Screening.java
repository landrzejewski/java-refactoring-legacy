package pl.training.workshop.m4.s08_movefield.step2;

/**
 * Krok 2: Move Field, czyli vipFromRow przechodzi do Hall.
 *
 * <p>Co się zmieniło: Screening nie ma już pola ani parametru konstruktora, a jego akcesor vipFromRow()
 * deleguje do sali. Hall dostał pole, parametr konstruktora (Change Signature) i akcesor.
 * Przenosimy w jednym ruchu, bez okresu, w którym obie klasy mają zapisywalną kopię (dual write).
 *
 * <p>Koszt: zmienił się sposób tworzenia sali i seansu, więc trzeba poprawić każde miejsce, które je
 * tworzy (tu adaptery w teście). W systemie z bazą danych to także migracja kolumny.
 * Ważne: to jest refaktoryzacja tylko wtedy, gdy wszystkie seanse jednej sali miały ten sam próg.
 * Jeśli dane się różniły, przeniesienie usuwa informację i trzeba najpierw ustalić, czy to był błąd.
 *
 * <p>Bez zmian: wycena. Co zostaje: odczyty przez przejściowy akcesor Screening.vipFromRow() (krok 3).
 */
public final class Screening {
    private final Hall hall;
    private final int format;

    public Screening(Hall hall, int format) {
        this.hall = hall;
        this.format = format;
    }

    public Hall hall() {
        return hall;
    }

    public int format() {
        return format;
    }

    public int vipFromRow() {
        return hall.vipFromRow();
    }

    public boolean isVip(int row) {
        return row >= vipFromRow();
    }
}
