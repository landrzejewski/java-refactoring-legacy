using Training.Workshop.M9.S02TableOwnership.Step2.Loyalty;

namespace Training.Workshop.M9.S02TableOwnership.Step2.Sales;

/// <summary>Jedyny moduł, który zna tabelę bookings: i do zapisu, i do odczytu.</summary>
public sealed class SalesModule
{
    private readonly Database _database;
    private readonly LoyaltyModule _loyalty;

    public SalesModule(Database database, LoyaltyModule loyalty)
    {
        _database = database;
        _loyalty = loyalty;
    }

    public string Book(string email, int amount)
    {
        var bookings = _database.Table("bookings");
        var id = "B" + (bookings.Size + 1);
        bookings.FindOrCreate(id).Set("id", id).Set("email", email).Set("amount", amount).Set("status", "NEW");
        return id;
    }

    public string Pay(string bookingId)
    {
        var booking = _database.Table("bookings").Find(bookingId);
        if (booking.Text("status") != "NEW")
        {
            return "ERROR: " + booking.Text("status");
        }
        booking.Set("status", "PAID");
        _loyalty.Award(booking.Text("email"), booking.Number("amount"));
        return "PAID " + booking.Number("amount");
    }

    public string PayWithPoints(string bookingId)
    {
        var booking = _database.Table("bookings").Find(bookingId);
        if (booking.Text("status") != "NEW")
        {
            return "ERROR: " + booking.Text("status");
        }
        if (!_loyalty.SpendForFreeTicket(booking.Text("email")))
        {
            return "ERROR: not enough points";
        }
        booking.Set("amount", 0).Set("status", "PAID");
        return "PAID WITH POINTS";
    }

    public IReadOnlyList<PaidBooking> PaidBookings()
    {
        return _database.Table("bookings").All()
            .Where(booking => booking.Text("status") == "PAID")
            .Select(booking => new PaidBooking(booking.Text("id"), booking.Number("amount")))
            .ToList();
    }
}
