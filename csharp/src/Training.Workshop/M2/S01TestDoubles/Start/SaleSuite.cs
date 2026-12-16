using Training.Workshop.Shared;

namespace Training.Workshop.M2.S01TestDoubles.Start;

/// <summary>
/// Start: wszyscy współpracownicy są mockami, a test sprawdza dokładną listę wywołań. Powtarza więc
/// implementację linia po linii, ale nie patrzy na żadną kwotę.
/// </summary>
public sealed class SaleSuite
{
    public IReadOnlyList<string> Run(TicketSale.Factory factory)
    {
        var checks = new Checks();
        var calls = new List<string>();
        var sale = factory(new PriceListMock(calls), new PaymentGatewayMock(calls), new SaleRepositoryMock(calls),
            new ReceiptSenderMock(calls));

        sale.Sell("DIUNA", 2, "4111", "anna@kino.pl");

        checks.EqualSequence("kolejność wywołań", ["PriceOf", "Charge", "Save", "Send"], calls);
        return checks.Failures();
    }

    private sealed class PriceListMock(List<string> calls) : IPriceList
    {
        public Money PriceOf(string screeningId)
        {
            calls.Add("PriceOf");
            return Money.Of("40.00");
        }
    }

    private sealed class PaymentGatewayMock(List<string> calls) : IPaymentGateway
    {
        public string Charge(string card, Money amount)
        {
            calls.Add("Charge");
            return "AUTH-7";
        }
    }

    private sealed class SaleRepositoryMock(List<string> calls) : ISaleRepository
    {
        public string Save(Sale sale)
        {
            calls.Add("Save");
            return "S1";
        }
    }

    private sealed class ReceiptSenderMock(List<string> calls) : IReceiptSender
    {
        public void Send(string email, string text) => calls.Add("Send");
    }
}
