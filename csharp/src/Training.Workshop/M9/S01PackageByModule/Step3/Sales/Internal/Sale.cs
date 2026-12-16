using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Step3.Sales.Internal;

internal sealed record Sale(string ScreeningId, string Email, int Tickets, Money Total);
