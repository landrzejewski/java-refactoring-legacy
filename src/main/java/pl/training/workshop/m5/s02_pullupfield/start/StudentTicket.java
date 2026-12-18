package pl.training.workshop.m5.s02_pullupfield.start;

/**
 * Stan wyjściowy sceny s02: bilet studencki.
 *
 * Miejsce na sali nazywa się tu {@code seatCode}, choć znaczy to samo co {@code seat} w innych biletach.
 * Drugie pole, {@code studentId}, to numer legitymacji: ten sam typ, zupełnie inne pojęcie.
 */
public final class StudentTicket extends Ticket {
    // to samo pojęcie co "seat" w innych biletach, tylko inna nazwa
    private final String seatCode;
    private final String studentId;

    public StudentTicket(String seatCode, String studentId) {
        this.seatCode = seatCode;
        this.studentId = studentId;
    }

    public String seatCode() {
        return seatCode;
    }

    @Override
    public String describe() {
        return "STUDENT " + seatCode + " (legitymacja " + studentId + ")";
    }
}
