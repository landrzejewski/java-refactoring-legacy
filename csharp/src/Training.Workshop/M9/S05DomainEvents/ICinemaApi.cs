namespace Training.Workshop.M9.S05DomainEvents;

/// <summary>
/// Stabilny kontrakt sceny. DeliverEvents uruchamia dostarczanie zdarzeń; w Start i Step1 nie ma czego dostarczać.
/// </summary>
public interface ICinemaApi
{
    string Book(string email, int amount);

    string Pay(string bookingId);

    void DeliverEvents();

    string Status(string bookingId);

    int Points(string email);

    IReadOnlyList<string> Mails();

    IReadOnlyList<string> CardCharges();
}
