package pl.training.workshop.m6.s19_visitor.step2;

/**
 * Krok 2: bez zmian względem kroku 1 - jedna metoda na rodzaj pozycji.
 *
 * <p>Macierz zmian: nowa operacja to nowa klasa implementująca ten interfejs (tanio). Nowy
 * rodzaj pozycji to nowa metoda tutaj, a więc zmiana we wszystkich trzech odwiedzających
 * (drogo). Visitor opłaca się, gdy rodzaje są stabilne, a operacje dochodzą.
 */
public interface OrderItemVisitor<R> {
    R visitTicket(TicketItem ticket);

    R visitSnack(SnackItem snack);

    R visitVoucher(VoucherItem voucher);
}
