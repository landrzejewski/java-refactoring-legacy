namespace Training.Workshop.M9.S06ModularMonolith.Step1.Loyalty;

/// <summary>Program lojalnościowy. Na razie tylko odczyt: punkty nalicza i odbiera sprzedaż.</summary>
public sealed class LoyaltyModule
{
    public int Points(string email)
    {
        return LegacyDb.Loyalty.GetValueOrDefault(email, 0);
    }
}
