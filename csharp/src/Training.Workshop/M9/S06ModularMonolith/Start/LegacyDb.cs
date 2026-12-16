namespace Training.Workshop.M9.S06ModularMonolith.Start;

/// <summary>"Baza danych" starego systemu: globalne, mutowalne słowniki dostępne z każdej klasy.</summary>
public static class LegacyDb
{
    public static readonly Dictionary<string, object?[]> Screenings = new();
    // internal: typ Booking jest wewnętrzny (C# nie pozwala wystawić go publicznym polem).
    internal static readonly Dictionary<string, Booking> Bookings = new();
    public static readonly Dictionary<string, int> Loyalty = new();
    public static int Sequence = 1;

    public static void Clear()
    {
        Screenings.Clear();
        Bookings.Clear();
        Loyalty.Clear();
        Sequence = 1;
        LegacyMailer.Sent.Clear();
        LegacyPaymentGateway.Charges.Clear();
    }
}
