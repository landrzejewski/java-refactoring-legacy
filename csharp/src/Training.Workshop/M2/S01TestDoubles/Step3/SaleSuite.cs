using Training.Workshop.Shared;

namespace Training.Workshop.M2.S01TestDoubles.Step3;

/// <summary>
/// Krok 3 (rozwiązanie): stub dla ceny, fake dla zapisu, spy dla potwierdzeń i jeden mock dla płatności.
/// Rolę obiektu zastępczego wybieramy osobno dla każdego współpracownika.
/// </summary>
public sealed class SaleSuite
{
    public IReadOnlyList<string> Run(TicketSale.Factory factory)
    {
        var checks = new Checks();
        var priceStub = new StubPriceList();
        var paymentMock = new ExpectingPaymentGateway("4111", Money.Of("80.00"), checks);
        var salesFake = new InMemorySaleRepository();
        var receiptSpy = new RecordingReceiptSender();
        var sale = factory(priceStub, paymentMock, salesFake, receiptSpy);

        var saleId = sale.Sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.Equal("zapisana sprzedaż", new Sale("DIUNA", 2, Money.Of("80.00"), "AUTH-7"), salesFake.Find(saleId));
        checks.EqualSequence("potwierdzenie", ["anna@kino.pl: Sprzedaz S1: 80.00"], receiptSpy.Sent());
        paymentMock.Verify();
        return checks.Failures();
    }

    private sealed class StubPriceList : IPriceList
    {
        public Money PriceOf(string screeningId) => Money.Of("40.00");
    }
}
