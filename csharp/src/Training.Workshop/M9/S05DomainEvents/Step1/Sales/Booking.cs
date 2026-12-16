namespace Training.Workshop.M9.S05DomainEvents.Step1.Sales;

/// <summary>Rezerwacja sprzedaży.</summary>
internal sealed class Booking(string id, string email, int amount)
{
    internal string Id { get; } = id;

    internal string Email { get; } = email;

    internal int Amount { get; } = amount;

    internal string Status { get; set; } = "NEW";
}
