package pl.training.workshop.m5.s11_constructorcall.start;

/**
 * Stan wyjściowy sceny s11: bilet VIP z salonikiem.
 *
 * {@code describe()} czyta pole {@code lounge}, które w chwili wywołania z konstruktora {@link Ticket}
 * ma jeszcze wartość {@code null}. Etykieta to {@code "Miejsce K12 (VIP: null)"} i już taka zostaje.
 */
public class VipTicket extends Ticket {
    private final String lounge;

    public VipTicket(String seat, String lounge) {
        super(seat);
        // wykonuje się dopiero po konstruktorze bazy, za późno dla describe()
        this.lounge = lounge;
    }

    @Override
    protected String describe() {
        return super.describe() + " (VIP: " + lounge + ")";
    }
}
