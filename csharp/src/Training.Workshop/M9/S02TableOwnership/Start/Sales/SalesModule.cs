namespace Training.Workshop.M9.S02TableOwnership.Start.Sales;

public sealed class SalesModule
{
    private readonly Database _database;

    public SalesModule(Database database)
    {
        _database = database;
    }

    public string Book(string email, int amount)
    {
        var bookings = _database.Table("bookings");
        var id = "B" + (bookings.Size + 1);
        bookings.FindOrCreate(id).Set("email", email).Set("amount", amount).Set("status", "NEW");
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
        // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
        var account = _database.Table("loyalty_points").FindOrCreate(booking.Text("email"));
        account.Set("points", account.Number("points") + booking.Number("amount") / 10);
        return "PAID " + booking.Number("amount");
    }
}
