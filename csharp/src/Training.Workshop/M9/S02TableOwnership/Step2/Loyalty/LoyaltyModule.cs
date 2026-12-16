namespace Training.Workshop.M9.S02TableOwnership.Step2.Loyalty;

/// <summary>Jedyny moduł, który zna tabelę loyalty_points i reguły naliczania punktów.</summary>
public sealed class LoyaltyModule
{
    private const int FreeTicket = 10;

    private readonly Database _database;

    public LoyaltyModule(Database database)
    {
        _database = database;
    }

    public int Points(string email) => Account(email).Number("points");

    public void Award(string email, int spent) => Account(email).Set("points", Points(email) + spent / 10);

    /// <summary>Pobiera punkty za darmowy bilet. Zwraca false i niczego nie zmienia, gdy jest ich za mało.</summary>
    public bool SpendForFreeTicket(string email)
    {
        if (Points(email) < FreeTicket)
        {
            return false;
        }
        Account(email).Set("points", Points(email) - FreeTicket);
        return true;
    }

    private Row Account(string email) => _database.Table("loyalty_points").FindOrCreate(email);
}
