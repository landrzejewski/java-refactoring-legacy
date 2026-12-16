using System.Globalization;
using System.Text;
using Training.Workshop.M9.S06ModularMonolith.Step4.Repertoire;
using Training.Workshop.M9.S06ModularMonolith.Step4.Sales;
using Training.Workshop.M9.S06ModularMonolith.Step4.Shared;

namespace Training.Workshop.M9.S06ModularMonolith.Step4.Reporting;

/// <summary>Raport dzienny i rozliczenie z dystrybutorem. Czyta tylko dane opublikowane przez sprzedaż i repertuar.</summary>
public sealed class ReportService
{
    private readonly BookingService _bookings;
    private readonly Screenings _screenings;

    public ReportService(BookingService bookings, Screenings screenings)
    {
        ArgumentNullException.ThrowIfNull(bookings);
        ArgumentNullException.ThrowIfNull(screenings);
        _bookings = bookings;
        _screenings = screenings;
    }

    public string DailyReport(DateOnly day)
    {
        var sb = new StringBuilder();
        sb.Append("RAPORT DZIENNY ").Append(day.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture)).Append('\n');
        var byTitle = new SortedDictionary<string, double[]>(StringComparer.Ordinal);
        double fees = 0;
        int tickets = 0;
        foreach (SoldTickets sold in _bookings.SoldTickets())
        {
            ScreeningInfo screening = _screenings.Get(sold.ScreeningId);
            if (DateOnly.FromDateTime(screening.Start) != day)
            {
                continue;
            }
            if (!byTitle.TryGetValue(screening.Title, out var row))
            {
                row = new double[2];
                byTitle[screening.Title] = row;
            }
            row[0] = row[0] + sold.Tickets;
            row[1] = row[1] + sold.TicketsSum;
            fees = fees + (sold.Total - sold.TicketsSum);
            tickets = tickets + sold.Tickets;
        }
        double revenue = 0;
        foreach (var e in byTitle)
        {
            sb.Append(e.Key).Append(": ").Append((int)e.Value[0])
                .Append(" bil., ").Append(Formats.Amount(e.Value[1])).Append('\n');
            revenue = revenue + e.Value[1];
        }
        sb.Append("Biletow: ").Append(tickets).Append('\n');
        sb.Append("Przychod z biletow: ").Append(Formats.Amount(revenue)).Append('\n');
        sb.Append("Oplaty rezerwacyjne: ").Append(Formats.Amount(fees)).Append('\n');
        sb.Append("Netto (bez VAT 8%): ").Append(Formats.Amount(revenue / 1.08)).Append('\n');
        return sb.ToString();
    }

    public string Settlement(string title, int week)
    {
        double revenue = 0;
        foreach (SoldTickets sold in _bookings.SoldTickets())
        {
            if (_screenings.Get(sold.ScreeningId).Title == title)
            {
                revenue = revenue + sold.TicketsSum;
            }
        }
        double share;
        if (week == 1)
        {
            share = revenue * 0.50;
        }
        else if (week == 2)
        {
            share = revenue * 0.40;
        }
        else
        {
            share = revenue * 0.35;
        }
        if (share < 500.00)
        {
            share = 500.00;
        }
        return "ROZLICZENIE " + title + " tydzien " + week + ": przychod "
            + Formats.Amount(revenue) + ", dla dystrybutora " + Formats.Amount(share);
    }
}
