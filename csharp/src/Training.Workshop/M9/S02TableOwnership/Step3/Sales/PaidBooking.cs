namespace Training.Workshop.M9.S02TableOwnership.Step3.Sales;

/// <summary>Opublikowany odczyt sprzedaży: tyle o opłaconej rezerwacji wolno wiedzieć innym modułom.</summary>
public sealed record PaidBooking(string BookingId, int Amount);
