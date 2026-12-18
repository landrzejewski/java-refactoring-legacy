package pl.training.workshop.m5.s02_pullupfield.step3;

/**
 * Krok 3 sceny s02: miejsce przeszło do bazy.
 *
 * {@code studentId} zostaje tutaj, bo znaczy coś innego niż miejsce. Ten sam typ to za mało, żeby łączyć pola.
 */
public final class StudentTicket extends Ticket {
    private final String studentId;

    public StudentTicket(String seat, String studentId) {
        super(seat);
        this.studentId = studentId;
    }

    @Override
    public String describe() {
        return "STUDENT " + seat() + " (legitymacja " + studentId + ")";
    }
}
