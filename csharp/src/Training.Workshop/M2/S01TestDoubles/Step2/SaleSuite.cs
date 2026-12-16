using Training.Workshop.Shared;

namespace Training.Workshop.M2.S01TestDoubles.Step2;

/// <summary>Krok 2: spy rejestruje potwierdzenia, więc test widzi także skutek, którego nie ma w repozytorium.</summary>
public sealed class SaleSuite
{
    public IReadOnlyList<string> Run(TicketSale.Factory factory)
    {
        var checks = new Checks();
        var priceStub = new StubPriceList();
        var paymentStub = new StubPaymentGateway();
        var salesFake = new InMemorySaleRepository();
        var receiptSpy = new RecordingReceiptSender();
        var sale = factory(priceStub, paymentStub, salesFake, receiptSpy);

        var saleId = sale.Sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.Equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.Of("80.00"), "AUTH-7"), salesFake.Find(saleId));
        checks.EqualSequence("potwierdzenie", ["anna@kino.pl: Sprzedaz S1: 80.00"], receiptSpy.Sent());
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
}
