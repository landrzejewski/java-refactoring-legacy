using Training.Workshop.Shared;

namespace Training.Workshop.M2.S02Coverage.Step3;

/// <summary>
/// Krok 3 (rozwiązanie): przypadki dobrane z reguł, a nie z raportu. Każda granica jest sprawdzona z obu stron,
/// a mała kwota pokazuje, że zwrot nie może być ujemny.
/// </summary>
public sealed class RefundSuite
{
    public IReadOnlyList<string> Run(IRefundPolicy policy)
    {
        var checks = new Checks();
        checks.Equal("po rozpoczęciu seansu nie ma zwrotu",
            Money.Of("0.00"), policy.Refund(0, Money.Of("100.00")));
        checks.Equal("godzinę wcześniej: połowa bez 3 zł",
            Money.Of("47.00"), policy.Refund(1, Money.Of("100.00")));
        checks.Equal("23 godziny wcześniej: połowa bez 3 zł",
            Money.Of("47.00"), policy.Refund(23, Money.Of("100.00")));
        checks.Equal("dokładnie 24 godziny wcześniej: całość bez 3 zł",
            Money.Of("97.00"), policy.Refund(24, Money.Of("100.00")));
        checks.Equal("zwrot nigdy nie jest ujemny",
            Money.Of("0.00"), policy.Refund(1, Money.Of("4.00")));
        return checks.Failures();
    }
}
