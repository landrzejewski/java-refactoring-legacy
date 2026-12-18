package pl.training.workshop.m6.s19_visitor.step1;

/**
 * Krok 1: rola <b>odwiedzającego</b> - jedna metoda na każdy rodzaj pozycji.
 *
 * <p>To jest lista rodzajów pozycji, której brakowało w start. Klasa, która implementuje ten
 * interfejs, musi obsłużyć wszystkie trzy rodzaje, inaczej się nie skompiluje. Dodanie czwartego
 * rodzaju to nowa metoda tutaj i błąd kompilacji w każdym odwiedzającym.
 */
public interface OrderItemVisitor<R> {
    R visitTicket(TicketItem ticket);

    R visitSnack(SnackItem snack);

    R visitVoucher(VoucherItem voucher);
}
