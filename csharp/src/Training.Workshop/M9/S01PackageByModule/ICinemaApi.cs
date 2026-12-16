namespace Training.Workshop.M9.S01PackageByModule;

/// <summary>Stabilny kontrakt sceny: to, co widzi klient aplikacji. Podział na moduły nie może go zmienić.</summary>
public interface ICinemaApi
{
    string Repertoire();

    string Sell(string screeningId, string email, int tickets);

    int Points(string email);
}
