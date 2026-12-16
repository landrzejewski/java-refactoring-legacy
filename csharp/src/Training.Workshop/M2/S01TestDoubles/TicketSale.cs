namespace Training.Workshop.M2.S01TestDoubles;

/// <summary>Testowany kod produkcyjny (stabilny): sprzedaż biletów z czterema współpracownikami.</summary>
public class TicketSale
{
    /// <summary>Tworzy sprzedaż z podanymi współpracownikami; dzięki temu test może podstawić także wersję z błędem.</summary>
    public delegate TicketSale Factory(IPriceList prices, IPaymentGateway payments, ISaleRepository sales,
        IReceiptSender receipts);

    public TicketSale(IPriceList prices, IPaymentGateway payments, ISaleRepository sales, IReceiptSender receipts)
    {
        Prices = prices;
        Payments = payments;
        Sales = sales;
        Receipts = receipts;
    }

    protected IPriceList Prices { get; }

    protected IPaymentGateway Payments { get; }

    protected ISaleRepository Sales { get; }

    protected IReceiptSender Receipts { get; }

    public virtual string Sell(string screeningId, int tickets, string card, string email)
    {
        var total = Prices.PriceOf(screeningId).Times(tickets);
        var authorization = Payments.Charge(card, total);
        var saleId = Sales.Save(new Sale(screeningId, tickets, total, authorization));
        Receipts.Send(email, "Sprzedaz " + saleId + ": " + total);
        return saleId;
    }
}
