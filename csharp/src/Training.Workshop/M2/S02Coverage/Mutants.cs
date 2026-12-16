using Training.Workshop.Shared;

namespace Training.Workshop.M2.S02Coverage;

/// <summary>
/// Mutanty (stabilne): kopie polityki zwrotów, każda z jednym celowym błędem. Test, który po takiej zmianie
/// nadal jest zielony, tego fragmentu tak naprawdę nie sprawdza. W projekcie robi to za nas np. Stryker.NET.
/// </summary>
public static class Mutants
{
    private static readonly Money NoLimit = Money.Of("-1000000.00");

    public static IReadOnlyList<(string Name, IRefundPolicy Policy)> All() =>
    [
        ("pełny zwrot dopiero od 25 h", new Mutant(25, 0, 50, "3.00", Money.Zero)),
        ("zwrot także w chwili rozpoczęcia", new Mutant(24, -1, 50, "3.00", Money.Zero)),
        ("40% zamiast 50%", new Mutant(24, 0, 40, "3.00", Money.Zero)),
        ("bez potrącenia", new Mutant(24, 0, 50, "0.00", Money.Zero)),
        ("ujemny zwrot", new Mutant(24, 0, 50, "3.00", NoLimit)),
    ];

    private sealed class Mutant(int fullFrom, int nothingFrom, int percent, string fee, Money minimum) : IRefundPolicy
    {
        public Money Refund(int hoursBefore, Money paid)
        {
            if (hoursBefore <= nothingFrom)
            {
                return Money.Zero;
            }
            var refund = hoursBefore < fullFrom ? paid.Percent(percent) : paid;
            return refund.Minus(Money.Of(fee)).Max(minimum);
        }
    }
}
