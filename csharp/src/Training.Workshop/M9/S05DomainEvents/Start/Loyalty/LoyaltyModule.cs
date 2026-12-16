using Training.Workshop.M9.S05DomainEvents.Start.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Start.Loyalty;

public sealed class LoyaltyModule
{
    private readonly Dictionary<string, int> _points = new();
    private readonly Faults _faults;
    private SalesModule? _sales;

    public LoyaltyModule(Faults faults)
    {
        _faults = faults;
    }

    /// <summary>Cykl nie pozwala przekazać SalesModule w konstruktorze, więc trzeba go dopiąć później.</summary>
    public void Connect(SalesModule sales) => _sales = sales;

    public void AwardFor(string bookingId)
    {
        _faults.CheckLoyalty();
        var sales = _sales ?? throw new InvalidOperationException("loyalty is not connected to sales");
        var email = sales.EmailOf(bookingId);
        _points[email] = Points(email) + sales.AmountOf(bookingId) / 10;
    }

    public int Points(string email) => _points.GetValueOrDefault(email, 0);
}
