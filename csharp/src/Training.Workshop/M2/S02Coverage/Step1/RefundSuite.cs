using Training.Workshop.Shared;

namespace Training.Workshop.M2.S02Coverage.Step1;

/// <summary>Krok 1: to samo wywołanie z asercją. Pokrycie się nie zmienia, ale test zaczyna cokolwiek sprawdzać.</summary>
public sealed class RefundSuite
{
    public IReadOnlyList<string> Run(IRefundPolicy policy)
    {
        var checks = new Checks();
        checks.Equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.Of("0.00"), policy.Refund(0, Money.Of("100.00")));
        return checks.Failures();
    }
}
