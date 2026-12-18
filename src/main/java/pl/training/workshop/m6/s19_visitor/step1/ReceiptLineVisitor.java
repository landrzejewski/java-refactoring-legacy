package pl.training.workshop.m6.s19_visitor.step1;

/**
 * Krok 1: pierwsza operacja przeniesiona do odwiedzającego - linia paragonu.
 *
 * <p>Trzy gałęzie dawnej metody {@code line} stały się trzema metodami {@code visit...}.
 * Tekst każdej linii jest identyczny jak w start. Odwiedzający jest bezstanowy, więc jedna
 * instancja może obsłużyć dowolnie wiele pozycji.
 */
public final class ReceiptLineVisitor implements OrderItemVisitor<String> {
    @Override
    public String visitTicket(TicketItem ticket) {
        return "Bilet " + ticket.title() + " " + ticket.format() + " " + ticket.price();
    }

    @Override
    public String visitSnack(SnackItem snack) {
        return snack.name() + " " + snack.price();
    }

    @Override
    public String visitVoucher(VoucherItem voucher) {
        return "Voucher " + voucher.code() + " -" + voucher.value();
    }
}
