namespace Training.Workshop.M9.S06ModularMonolith.Step2.Loyalty;

/// <summary>Właściciel punktów i reguły "punkt za każde pełne 10 zł za bilety".</summary>
public sealed class LoyaltyModule
{
    private readonly Dictionary<string, int> _points = new();

    public int Points(string email) => _points.GetValueOrDefault(email, 0);

    public int PointsFor(double ticketsSum) => (int)(ticketsSum / 10);

    public void Award(string email, double ticketsSum)
    {
        _points[email] = Points(email) + PointsFor(ticketsSum);
    }

    public void TakeBack(string email, double ticketsSum)
    {
        _points[email] = Math.Max(0, Points(email) - PointsFor(ticketsSum));
    }
}
