using Training.Workshop.Shared;

namespace Training.Workshop.M2.S01TestDoubles.Step3;

/// <summary>
/// Mock: z góry zna oczekiwany protokół i sam go weryfikuje. Używamy go tylko tutaj, bo liczba obciążeń karty
/// jest częścią kontraktu, a nie szczegółem implementacji.
/// </summary>
internal sealed class ExpectingPaymentGateway(string expectedCard, Money expectedAmount, Checks checks)
    : IPaymentGateway
{
    private int _calls;

    public string Charge(string card, Money amount)
    {
        _calls++;
        checks.Equal("karta", expectedCard, card);
        checks.Equal("kwota obciążenia", expectedAmount, amount);
        return "AUTH-7";
    }

    internal void Verify() => checks.Equal("dokładnie jedno obciążenie", 1, _calls);
}
