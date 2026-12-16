using Training.Workshop.M9.S06ModularMonolith.Step3.Loyalty;
using Training.Workshop.M9.S06ModularMonolith.Step3.Notifications;
using Training.Workshop.M9.S06ModularMonolith.Step3.Repertoire;
using Training.Workshop.M9.S06ModularMonolith.Step3.Reporting;
using Training.Workshop.M9.S06ModularMonolith.Step3.Sales;

namespace Training.Workshop.M9.S06ModularMonolith.Step3;

/// <summary>
/// Krok 3: sprzedaż ogłasza zdarzenia, a program lojalnościowy i powiadomienia ich słuchają. Format kwot trafia
/// do małego wspólnego jądra. Cykl sprzedaż - powiadomienia znika. Kolejność odbiorców jest jawna w Publish.
/// </summary>
public class CinemaManager
{
    /// <summary>Hak dla testów dodany "na chwilę" w 2019 roku.</summary>
    internal static Func<DateTime> Clock = () => DateTime.Now;

    private readonly Screenings _screenings = new();
    private readonly LoyaltyModule _loyalty = new();
    private readonly NotificationService _notifications;
    private readonly BookingService _bookings;
    private readonly ReportService _reports;

    public CinemaManager()
    {
        _notifications = new NotificationService(_loyalty);
        _bookings = new BookingService(_screenings, Publish, () => Clock());
        _reports = new ReportService(_bookings, _screenings);
    }

    private void Publish(SalesEvent @event)
    {
        _loyalty.On(@event);
        _notifications.On(@event);
    }

    public void AddScreening(string id, string title, int format,
        DateTime start, int rows, int seatsPerRow, int vipFromRow)
    {
        _screenings.Add(id, title, format, start, rows, seatsPerRow, vipFromRow);
    }

    public string Book(string screeningId, string email, string? phone,
        string[]? seats, string[]? types, bool web, bool ownGlasses)
    {
        return _bookings.Book(screeningId, email, phone, seats, types, web, ownGlasses);
    }

    public string Pay(string bookingId, string? card) => _bookings.Pay(bookingId, card);

    public string Cancel(string bookingId) => _bookings.Cancel(bookingId);

    public void ExpireOld() => _bookings.ExpireOld();

    public string Use(string bookingId) => _bookings.Use(bookingId);

    public int LoyaltyPoints(string email) => _loyalty.Points(email);

    public string DailyReport(DateOnly day) => _reports.DailyReport(day);

    public string Settlement(string title, int week) => _reports.Settlement(title, week);

    public List<string> FreeSeats(string screeningId) => _screenings.FreeSeats(screeningId);
}
