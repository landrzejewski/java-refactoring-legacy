using Training.Workshop.Shared;

namespace Training.Workshop.M2.S01TestDoubles;

// Współpracownicy sprzedaży (stabilna część sceny). W teście każdego z nich zastępuje obiekt zastępczy.

public interface IPriceList
{
    Money PriceOf(string screeningId);
}

public interface IPaymentGateway
{
    /// <summary>Obciąża kartę i zwraca numer autoryzacji.</summary>
    string Charge(string card, Money amount);
}

public interface ISaleRepository
{
    /// <summary>Zapisuje sprzedaż i zwraca jej numer.</summary>
    string Save(Sale sale);
}

public interface IReceiptSender
{
    void Send(string email, string text);
}

public sealed record Sale(string ScreeningId, int Tickets, Money Total, string Authorization);
