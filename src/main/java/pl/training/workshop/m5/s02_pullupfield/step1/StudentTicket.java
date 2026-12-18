package pl.training.workshop.m5.s02_pullupfield.step1;

/**
 * Krok 1 sceny s02: Rename Field i Rename Method ({@code seatCode} na {@code seat}).
 *
 * Co się zmieniło: pole, parametr konstruktora i akcesor mają nazwę {@code seat}, tak jak w pozostałych
 * biletach. To samo znaczenie dostaje tę samą nazwę, bez tego IDE nie połączy pól w bazie.
 *
 * Co bez zmian: zachowanie i pole {@code studentId}, które znaczy coś innego i zostaje w tej klasie.
 * Rename jest bezpieczny, bo nikt spoza klasy nie wołał {@code seatCode()}.
 */
public final class StudentTicket extends Ticket {
    // zmienione w kroku 1: było seatCode
    private final String seat;
    private final String studentId;

    public StudentTicket(String seat, String studentId) {
        this.seat = seat;
        this.studentId = studentId;
    }

    public String seat() {
        return seat;
    }

    @Override
    public String describe() {
        return "STUDENT " + seat + " (legitymacja " + studentId + ")";
    }
}
