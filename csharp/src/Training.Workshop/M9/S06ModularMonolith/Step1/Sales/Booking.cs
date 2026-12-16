namespace Training.Workshop.M9.S06ModularMonolith.Step1.Sales;

/// <summary>Rezerwacja. Status zostaje kodem int jak w starym systemie.</summary>
public sealed class Booking
{
    // status: 0 = NEW, 1 = PAID, 2 = USED, 3 = EXPIRED, 4 = CANCELLED

    public Booking(string id, string screeningId, string email, string? phone, string[] seats, string[] types,
        bool web, double total, DateTime createdAt, double ticketsSum)
    {
        Id = id;
        ScreeningId = screeningId;
        Email = email;
        Phone = phone;
        Seats = seats;
        Types = types;
        Web = web;
        Total = total;
        CreatedAt = createdAt;
        TicketsSum = ticketsSum;
    }

    public string Id { get; }

    public string ScreeningId { get; }

    public string Email { get; }

    public string? Phone { get; }

    public string[] Seats { get; }

    public string[] Types { get; }

    public bool Web { get; }

    public double Total { get; }

    public DateTime CreatedAt { get; }

    public double TicketsSum { get; }

    public int Status { get; set; }

    public string? Card { get; private set; }

    public void MarkPaid(string? card)
    {
        Status = 1;
        Card = card;
    }
}
