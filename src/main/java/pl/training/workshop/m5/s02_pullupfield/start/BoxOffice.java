package pl.training.workshop.m5.s02_pullupfield.start;

/**
 * Stan wyjściowy sceny s02: klient tworzy bilety.
 *
 * Bilet normalny powstaje w dwóch krokach (konstruktor, potem setter), a pozostałe w jednym.
 * Klient musi znać tę różnicę w cyklu życia.
 */
public final class BoxOffice {
    public String describe(String kind, String seat, String studentId) {
        return switch (kind) {
            case "STUDENT" -> new StudentTicket(seat, studentId).describe();
            case "VIP" -> new VipTicket(seat).describe();
            default -> {
                StandardTicket ticket = new StandardTicket();
                ticket.setSeat(seat);
                yield ticket.describe();
            }
        };
    }
}
