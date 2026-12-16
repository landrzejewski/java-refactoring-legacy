using Training.Workshop.Shared;

namespace Training.Workshop.M2.S02Coverage;

/// <summary>Testowany kod produkcyjny (stabilny) z dopisanymi licznikami pokrycia.</summary>
public sealed class TracedRefundPolicy(Coverage coverage) : IRefundPolicy
{
    internal const int Lines = 5;
    internal const int Branches = 4;
    private static readonly Money Fee = Money.Of("3.00");

    public Money Refund(int hoursBefore, Money paid)
    {
        coverage.Line(1);
        var refund = paid;
        if (coverage.Branch("mniej niż 24 h", hoursBefore < 24))
        {
            coverage.Line(2);
            refund = paid.Percent(50);
        }
        coverage.Line(3);
        refund = refund.Minus(Fee).Max(Money.Zero);
        if (coverage.Branch("po rozpoczęciu", hoursBefore <= 0))
        {
            coverage.Line(4);
            refund = Money.Zero;
        }
        coverage.Line(5);
        return refund;
    }
}
