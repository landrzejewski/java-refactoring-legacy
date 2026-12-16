namespace Training.Workshop.M9.S02TableOwnership.Step1.Reporting;

public sealed class Reports
{
    private readonly Database _database;

    public Reports(Database database)
    {
        _database = database;
    }

    public string Revenue()
    {
        int count = 0;
        int sum = 0;
        foreach (var booking in _database.Table("bookings").All())
        {
            if (booking.Text("status") == "PAID")
            {
                count++;
                sum += booking.Number("amount");
            }
        }
        return count + " paid, revenue " + sum;
    }
}
