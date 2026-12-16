using Training.Workshop.M9.S06ModularMonolith.Step4.Sales;

namespace Training.Workshop.M9.S06ModularMonolith.Step4.Loyalty;

/// <summary>Właściciel punktów. Reaguje na zdarzenia sprzedaży, zamiast czekać na jej polecenia.</summary>
public sealed class LoyaltyModule
{
    private readonly Dictionary<string, int> _points = new();

    public void On(SalesEvent @event)
    {
        switch (@event)
        {
            case SalesEvent.TicketsPaid paid:
                _points[paid.Email] = Points(paid.Email) + PointsFor(paid.TicketsSum);
                break;
            case SalesEvent.BookingCancelled cancelled:
                TakeBack(cancelled.Email, PointsFor(cancelled.TicketsSum));
                break;
            default:
                // pozostałe zdarzenia nie zmieniają punktów
                break;
        }
    }

    public int Points(string email) => _points.GetValueOrDefault(email, 0);

    public int PointsFor(double ticketsSum) => (int)(ticketsSum / 10);

    private void TakeBack(string email, int lost)
    {
        if (lost > 0)
        {
            _points[email] = Math.Max(0, Points(email) - lost);
        }
    }
}
