namespace Training.Workshop.M9.S02TableOwnership.Start.Loyalty;

public sealed class LoyaltyModule
{
    private const int FreeTicket = 10;

    private readonly Database _database;

    public LoyaltyModule(Database database)
    {
        _database = database;
    }

    public int Points(string email) => _database.Table("loyalty_points").FindOrCreate(email).Number("points");

    public string PayWithPoints(string bookingId)
    {
        var booking = _database.Table("bookings").Find(bookingId);
        if (booking.Text("status") != "NEW")
        {
            return "ERROR: " + booking.Text("status");
        }
        var account = _database.Table("loyalty_points").FindOrCreate(booking.Text("email"));
        if (account.Number("points") < FreeTicket)
        {
            return "ERROR: not enough points";
        }
        account.Set("points", account.Number("points") - FreeTicket);
        // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
        booking.Set("amount", 0).Set("status", "PAID");
        return "PAID WITH POINTS";
    }
}
