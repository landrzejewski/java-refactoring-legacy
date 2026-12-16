using Training.Workshop.Shared;

namespace Training.Workshop.M2.S02Coverage.Start;

/// <summary>
/// Start: test napisany dla raportu. Jedno wywołanie przechodzi przez wszystkie linie, a brak asercji
/// sprawia, że nic nie może się nie udać.
/// </summary>
public sealed class RefundSuite
{
    public IReadOnlyList<string> Run(IRefundPolicy policy)
    {
        var checks = new Checks();
        policy.Refund(0, Money.Of("100.00"));
        return checks.Failures();
    }
}
