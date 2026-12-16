namespace Training.Workshop.M2.S01TestDoubles;

/// <summary>
/// Wersje TicketSale, na których sprawdzamy jakość testów (stabilna część sceny). Dobry zestaw przepuszcza
/// kod poprawny i nieszkodliwą refaktoryzację, a zatrzymuje każdy błąd.
/// </summary>
public static class Variants
{
    public static IReadOnlyList<(string Name, TicketSale.Factory Create)> All() =>
    [
        ("poprawny kod", (prices, payments, sales, receipts) =>
            new TicketSale(prices, payments, sales, receipts)),
        ("refaktoryzacja: cena czytana dwa razy", (prices, payments, sales, receipts) =>
            new PriceReadTwice(prices, payments, sales, receipts)),
        ("błąd: zła kwota", (prices, payments, sales, receipts) =>
            new WrongTotal(prices, payments, sales, receipts)),
        ("błąd: brak potwierdzenia", (prices, payments, sales, _) =>
            new TicketSale(prices, payments, sales, new LostReceipts())),
        ("błąd: podwójne obciążenie", (prices, payments, sales, receipts) =>
            new DoubleCharge(prices, payments, sales, receipts)),
    ];

    /// <summary>Ten sam wynik i te same skutki. Zmienia się tylko liczba odczytów cennika.</summary>
    private sealed class PriceReadTwice(IPriceList prices, IPaymentGateway payments, ISaleRepository sales,
        IReceiptSender receipts) : TicketSale(prices, payments, sales, receipts)
    {
        public override string Sell(string screeningId, int tickets, string card, string email)
        {
            Prices.PriceOf(screeningId);
            return base.Sell(screeningId, tickets, card, email);
        }
    }

    private sealed class WrongTotal(IPriceList prices, IPaymentGateway payments, ISaleRepository sales,
        IReceiptSender receipts) : TicketSale(prices, payments, sales, receipts)
    {
        public override string Sell(string screeningId, int tickets, string card, string email)
        {
            return base.Sell(screeningId, tickets + 1, card, email);
        }
    }

    private sealed class LostReceipts : IReceiptSender
    {
        public void Send(string email, string text)
        {
        }
    }

    private sealed class DoubleCharge(IPriceList prices, IPaymentGateway payments, ISaleRepository sales,
        IReceiptSender receipts) : TicketSale(prices, payments, sales, receipts)
    {
        public override string Sell(string screeningId, int tickets, string card, string email)
        {
            var total = Prices.PriceOf(screeningId).Times(tickets);
            Payments.Charge(card, total);
            var authorization = Payments.Charge(card, total);
            var saleId = Sales.Save(new Sale(screeningId, tickets, total, authorization));
            Receipts.Send(email, "Sprzedaz " + saleId + ": " + total);
            return saleId;
        }
    }
}
