package pl.training.workshop.m5.s10_fieldhiding.step2;

/**
 * Krok 2 sceny s10: prawdziwy override z {@code @Override}.
 *
 * Adnotacja sprawia, że kompilator sprawdza, czy metoda naprawdę coś nadpisuje. Na metodzie
 * statycznej z kroku 1 dałaby błąd kompilacji, i o to chodzi.
 */
public class StudentTicket extends Ticket {
    public StudentTicket() {
        super("STUDENT");
    }

    @Override
    public String category() {
        return "BILET ULGOWY";
    }
}
