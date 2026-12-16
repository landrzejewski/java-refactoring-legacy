using Training.Workshop.Shared;

namespace Training.Workshop.M2.S01TestDoubles.Step1;

/// <summary>
/// Krok 1: stuby podają dane wejściowe, a fake przechowuje wynik. Test sprawdza, co zostało zapisane,
/// a nie jak kod do tego doszedł. Nie widzi jednak skutków poza repozytorium.
/// </summary>
public sealed class SaleSuite
{
    public IReadOnlyList<string> Run(TicketSale.Factory factory)
    {
        var checks = new Checks();
        var priceStub = new StubPriceList();
        var paymentStub = new StubPaymentGateway();
        var salesFake = new InMemorySaleRepository();
        var sale = factory(priceStub, paymentStub, salesFake, new IgnoredReceipts());

        var saleId = sale.Sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.Equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.Of("80.00"), "AUTH-7"), salesFake.Find(saleId));
        return checks.Failures();
    }

    private sealed class StubPriceList : IPriceList
    {
        public Money PriceOf(string screeningId) => Money.Of("40.00");
    }

    private sealed class StubPaymentGateway : IPaymentGateway
    {
        public string Charge(string card, Money amount) => "AUTH-7";
    }

    private sealed class IgnoredReceipts : IReceiptSender
    {
        public void Send(string email, string text)
        {
        }
    }
}
