namespace Training.Workshop.M9.S02TableOwnership;

/// <summary>Stabilny kontrakt sceny: operacje widoczne dla kasjera i księgowości.</summary>
public interface ICinemaApi
{
    string Book(string email, int amount);

    string Pay(string bookingId);

    /// <summary>Zamienia 10 punktów na darmową rezerwację.</summary>
    string PayWithPoints(string bookingId);

    int Points(string email);

    string RevenueReport();
}
