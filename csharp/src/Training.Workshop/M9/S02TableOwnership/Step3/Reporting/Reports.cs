using Training.Workshop.M9.S02TableOwnership.Step3.Sales;

namespace Training.Workshop.M9.S02TableOwnership.Step3.Reporting;

/// <summary>Raport czyta opublikowane dane sprzedaży. Zmiana kolumn w tabeli bookings już go nie zepsuje.</summary>
public sealed class Reports
{
    private readonly SalesModule _sales;

    public Reports(SalesModule sales)
    {
        _sales = sales;
    }

    public string Revenue()
    {
        IReadOnlyList<PaidBooking> paid = _sales.PaidBookings();
        return paid.Count + " paid, revenue " + paid.Sum(booking => booking.Amount);
    }
}
