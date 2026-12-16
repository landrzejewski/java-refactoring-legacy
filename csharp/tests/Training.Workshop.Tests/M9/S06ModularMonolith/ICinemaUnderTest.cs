namespace Training.Workshop.Tests.M9.S06ModularMonolith;

/// <summary>
/// Publiczne API CinemaManager plus dostęp do efektów ubocznych. Każdy wariant ma adapter Driver
/// we własnej przestrzeni nazw testów. API jest takie samo we wszystkich krokach: to warunek całej kampanii.
/// </summary>
public interface ICinemaUnderTest
{
    void Reset();

    void Clock(Func<DateTime> clock);

    void AddScreening(string id, string title, int format, DateTime start, int rows, int seatsPerRow,
        int vipFromRow);

    string Book(string screeningId, string email, string? phone, string[]? seats, string[]? types, bool web,
        bool ownGlasses);

    string Pay(string bookingId, string? card);

    string Cancel(string bookingId);

    void ExpireOld();

    string Use(string bookingId);

    int LoyaltyPoints(string email);

    IReadOnlyList<string> FreeSeats(string screeningId);

    string DailyReport(DateOnly day);

    string Settlement(string title, int week);

    IReadOnlyList<string> SentMessages();

    IReadOnlyList<string> GatewayOperations();
}
