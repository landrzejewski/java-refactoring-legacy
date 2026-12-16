using Training.Workshop.Shared;

namespace Training.Workshop.M2.S02Coverage.Step2;

/// <summary>Krok 2: raport pokazał niewykonane gałęzie, więc dochodzi przypadek, w którym oba warunki są fałszywe.</summary>
public sealed class RefundSuite
{
    public IReadOnlyList<string> Run(IRefundPolicy policy)
    {
        var checks = new Checks();
        checks.Equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.Of("0.00"), policy.Refund(0, Money.Of("100.00")));
        checks.Equal("dwa dni wcześniej: całość bez 3 zł",
            Money.Of("97.00"), policy.Refund(48, Money.Of("100.00")));
        return checks.Failures();
    }
}
