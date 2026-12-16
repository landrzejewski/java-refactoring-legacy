using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Step1.Sales;

public sealed record Sale(string ScreeningId, string Email, int Tickets, Money Total);
