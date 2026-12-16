using Training.Workshop.M9.S06ModularMonolith.Step1.Notifications;
using Training.Workshop.M9.S06ModularMonolith.Step1.Payments;
using Training.Workshop.M9.S06ModularMonolith.Step1.Sales;

namespace Training.Workshop.M9.S06ModularMonolith.Step1;

/// <summary>"Baza danych" starego systemu: globalne, mutowalne słowniki dostępne z każdej klasy.</summary>
public static class LegacyDb
{
    public static readonly Dictionary<string, object?[]> Screenings = new();
    public static readonly Dictionary<string, Booking> Bookings = new();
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
