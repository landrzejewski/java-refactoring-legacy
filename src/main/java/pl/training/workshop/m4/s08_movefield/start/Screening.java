package pl.training.workshop.m4.s08_movefield.start;

/**
 * Start: próg VIP (vipFromRow) jest polem SEANSU, choć opisuje układ SALI.
 *
 * <p>Co boli: każdy seans w tej samej sali niesie własną kopię progu i nic nie pilnuje, żeby kopie były
 * zgodne. Ten sam fotel bywa VIP na jednym seansie i zwykły na drugim
 * (S08SingleSourceOfTruthTest.startLetsScreeningsInOneHallDisagree).
 *
 * <p>Na co patrzeć: kto czyta pole. Jest pakietowe (bez private), więc SeatPricer czyta je bezpośrednio,
 * z pominięciem metody isVip. Zanim pole zmieni właściciela, sprawdź, w ilu miejscach ktoś czyta
 * je wprost.
 */
public final class Screening {
    private final Hall hall;
    private final int format;
    final int vipFromRow;

    public Screening(Hall hall, int format, int vipFromRow) {
        this.hall = hall;
        this.format = format;
        this.vipFromRow = vipFromRow;
    }

    public Hall hall() {
        return hall;
    }

    public int format() {
        return format;
    }

    public boolean isVip(int row) {
        return row >= vipFromRow;
    }
}
