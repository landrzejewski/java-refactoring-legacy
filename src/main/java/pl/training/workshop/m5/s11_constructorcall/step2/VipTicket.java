package pl.training.workshop.m5.s11_constructorcall.step2;

/**
 * Krok 2 sceny s11: zwykła kolejność, najpierw {@code super(seat)}, potem pole.
 *
 * Kolejność nie ma już wpływu na wynik, bo baza nie woła {@code describe()} w konstruktorze.
 */
public class VipTicket extends Ticket {
    private final String lounge;

    public VipTicket(String seat, String lounge) {
        super(seat);
        this.lounge = lounge;
    }

    @Override
    protected String describe() {
        return super.describe() + " (VIP: " + lounge + ")";
    }
}
